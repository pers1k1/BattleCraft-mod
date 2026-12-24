package com.persiki84.battlecraft.vehicles;

import com.persiki84.battlecraft.BattleCraftMod;
import com.persiki84.battlecraft.mode.MatchEconomy;
import com.persiki84.battlecraft.mode.ModeLimits;
import com.persiki84.shared.WorldFiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;

// WHY: лимит считает живую технику команды: машина записывается за командой того, кто открыл
// WHY: контейнер ломиком, это единственный миг, когда SuperbWarfare знает игрока. Открытие ставит
// WHY: бронь на место контейнера, через секунду машина появляется и получает метку в своих данных,
// WHY: с ней переживает рестарт и упаковку. Обломок и убранная машина слот освобождают
public final class VehicleQuota {
    private static final String TEAM_KEY = "battlecraft_vehicle_team";
    private static final String CLASS_KEY = "battlecraft_vehicle_class";
    private static final long RESERVE_TICKS = 60L;
    private static final double SPAWN_REACH = 1.5;

    private record Owned(String team, VehicleClass type) {}

    private record Reserve(GlobalPos place, String team, VehicleClass type, long until) {}

    private static final Map<UUID, Owned> live = new HashMap<>();
    private static final Map<GlobalPos, Reserve> reserved = new HashMap<>();

    private static Path file;
    private static boolean dirty;
    private static boolean failed;

    private VehicleQuota() {}

    // WHY: чанк с живой техникой может загрузиться через несколько часов после старта.
    static void open(Path path) {
        clear();
        file = path;
        if (!Files.exists(path)) return;
        try (var stream = Files.newInputStream(path)) {
            CompoundTag index = NbtIo.readCompressed(stream);
            if (index.getInt("version") != 1 || !index.contains("vehicles", Tag.TAG_COMPOUND)) {
                throw new IOException("Unknown vehicle index");
            }
            CompoundTag vehicles = index.getCompound("vehicles");
            for (String id : vehicles.getAllKeys()) {
                CompoundTag entry = vehicles.getCompound(id);
                String team = entry.getString(TEAM_KEY);
                VehicleClass type = VehicleClass.valueOf(entry.getString(CLASS_KEY));
                if (team.isBlank() || !type.limited()) throw new IOException("Invalid vehicle entry");
                live.put(UUID.fromString(id), new Owned(team, type));
            }
        } catch (IOException | RuntimeException error) {
            failed = true;
            BattleCraftMod.LOGGER.error("Cannot load vehicle limits from {}, limited vehicles disabled", path, error);
        }
    }

    static void flush() {
        if (file == null || !dirty || failed) return;
        CompoundTag vehicles = new CompoundTag();
        live.forEach((id, owned) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString(TEAM_KEY, owned.team());
            entry.putString(CLASS_KEY, owned.type().name());
            vehicles.put(id.toString(), entry);
        });
        CompoundTag root = new CompoundTag();
        root.putInt("version", 1);
        root.put("vehicles", vehicles);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            NbtIo.writeCompressed(root, temp.toFile());
            WorldFiles.moveIntoPlace(temp, file);
            dirty = false;
        } catch (IOException error) {
            BattleCraftMod.LOGGER.error("Failed to persist vehicle limits to {}", file, error);
        }
    }

    static void record(UUID id, String team, VehicleClass type) {
        Owned entry = new Owned(team, type);
        if (!entry.equals(live.put(id, entry))) {
            dirty = true;
            flush();
        }
    }

    public static int limit(VehicleClass type) {
        return switch (type) {
            case ARMED -> MatchEconomy.armedLimit();
            case AIR -> MatchEconomy.airLimit();
            case NONE -> ModeLimits.NO_LIMIT;
        };
    }

    public static int used(String team, VehicleClass type) {
        int count = 0;
        for (Owned owned : live.values()) {
            if (owned.type() == type && owned.team().equals(team)) count++;
        }
        for (Reserve reserve : reserved.values()) {
            if (reserve.type() == type && reserve.team().equals(team)) count++;
        }
        return count;
    }

    public static int room(@Nullable String team, VehicleClass type) {
        int limit = limit(type);
        if (!type.limited() || limit == ModeLimits.NO_LIMIT || team == null) return Integer.MAX_VALUE;
        return failed ? 0 : Math.max(0, limit - used(team, type));
    }

    @Nullable
    public static Component refusal(@Nullable String team, VehicleClass type) {
        if (room(team, type) > 0) return null;
        return Component.translatable("battlecraft.vehicles.limit", Component.translatable(
                "battlecraft.vehicles.class." + type.key()), Math.max(0, limit(type)));
    }

    static void reserve(Level level, BlockPos pos, String team, VehicleClass type) {
        GlobalPos place = GlobalPos.of(level.dimension(), pos.immutable());
        reserved.put(place, new Reserve(place, team, type, level.getGameTime() + RESERVE_TICKS));
    }

    // WHY: свежая машина ищет бронь на месте контейнера; чужая метка (упакованную машину развернул
    // WHY: враг) перезаписывается командой открывшего
    static void spawned(Entity vehicle) {
        Reserve reserve = reserveAt(vehicle);
        if (reserve != null) {
            reserved.remove(reserve.place());
            CompoundTag data = vehicle.getPersistentData();
            data.putString(TEAM_KEY, reserve.team());
            data.putString(CLASS_KEY, reserve.type().name());
        }
        remember(vehicle);
    }

    static void remember(Entity vehicle) {
        CompoundTag data = vehicle.getPersistentData();
        if (VehicleBridge.wrecked(vehicle)) {
            release(vehicle.getUUID());
            return;
        }
        if (data.getString(TEAM_KEY).isBlank()) return;
        VehicleClass type = VehicleClass.of(vehicle.getType());
        if (type.limited()) record(vehicle.getUUID(), data.getString(TEAM_KEY), type);
    }

    public static void release(UUID vehicle) {
        if (live.remove(vehicle) != null) {
            dirty = true;
            flush();
        }
    }

    @Nullable
    private static Reserve reserveAt(Entity vehicle) {
        VehicleClass type = VehicleClass.of(vehicle.getType());
        Reserve closest = null;
        double best = SPAWN_REACH * SPAWN_REACH;
        for (Reserve reserve : reserved.values()) {
            if (reserve.place().dimension() != vehicle.level().dimension() || reserve.type() != type
                    || reserve.until() < vehicle.level().getGameTime()) continue;
            double distance = vehicle.position().distanceToSqr(reserve.place().pos().getCenter());
            if (distance > best || (distance == best && closest != null
                    && reserve.place().pos().compareTo(closest.place().pos()) >= 0)) continue;
            closest = reserve;
            best = distance;
        }
        return closest;
    }

    static void expire(Level level) {
        long now = level.getGameTime();
        Iterator<Reserve> pending = reserved.values().iterator();
        while (pending.hasNext()) {
            Reserve reserve = pending.next();
            if (reserve.place().dimension() == level.dimension() && reserve.until() < now) pending.remove();
        }
    }

    static void clear() {
        file = null;
        failed = false;
        dirty = false;
        live.clear();
        reserved.clear();
    }
}
