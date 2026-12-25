package com.persiki84.battlecraft.parcool;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;

// ParCool 3.4.3.3 exposes the same action list on both logical sides.
public final class ParkourActions {
    private static final String PREFIX = "com.alrex.parcool.common.action.impl.";
    private static final int HANDS = 1;
    private static final int DODGE = 2;
    private static final int RUN = 4;

    private ParkourActions() {}

    private static final class Holder {
        private static final Binding INSTANCE = bind();
    }

    public static boolean busy(Player player) {
        return (state(player) & HANDS) != 0;
    }

    public static boolean running(Player player) {
        return (state(player) & RUN) != 0;
    }

    public static boolean blocksFire(Player player, boolean hideWeapon, boolean blockDodge) {
        return (hideWeapon || blockDodge) && blocksFire(state(player), hideWeapon, blockDodge);
    }

    static boolean blocksFire(int state, boolean hideWeapon, boolean blockDodge) {
        return hideWeapon && (state & HANDS) != 0 || blockDodge && (state & DODGE) != 0;
    }

    private static int state(Player player) {
        Binding api = Holder.INSTANCE;
        if (api == null || player == null) return 0;
        try {
            Object state = api.capability.invokeExact(player);
            return state == null ? 0 : api.actions.read(state);
        } catch (Throwable failure) {
            if (failure instanceof Error error) throw error;
            // A missing capability during respawn must not disable later checks.
            return 0;
        }
    }

    // get(Class) throws when the capability does not contain that action. Read only installed actions.
    record Actions(MethodHandle list, MethodHandle doing) {
        static Actions resolve(Class<?> state, Class<?> action) throws ReflectiveOperationException {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            return new Actions(lookup.findVirtual(state, "getList", MethodType.methodType(List.class))
                    .asType(MethodType.methodType(List.class, Object.class)),
                    lookup.findVirtual(action, "isDoing", MethodType.methodType(boolean.class))
                            .asType(MethodType.methodType(boolean.class, Object.class)));
        }

        int read(Object state) throws Throwable {
            List<?> actions = (List<?>) list.invokeExact(state);
            int flags = 0;
            for (int i = 0; i < actions.size(); i++) {
                Object action = actions.get(i);
                if (action != null && (boolean) doing.invokeExact(action)) flags |= flag(action.getClass().getName());
            }
            return flags;
        }
    }

    static int flag(String action) {
        return switch (action) {
            case PREFIX + "ClimbUp", PREFIX + "Vault", PREFIX + "ClingToCliff", PREFIX + "HangDown",
                    PREFIX + "WallJump", PREFIX + "HorizontalWallRun", PREFIX + "VerticalWallRun",
                    PREFIX + "WallSlide", PREFIX + "ClimbPoles", PREFIX + "RideZipline", PREFIX + "JumpFromBar",
                    PREFIX + "CatLeap", PREFIX + "Flipping", PREFIX + "Roll", PREFIX + "Dive",
                    PREFIX + "SkyDive", PREFIX + "FastSwim", PREFIX + "Slide" -> HANDS;
            case PREFIX + "Dodge" -> DODGE;
            case PREFIX + "FastRun" -> RUN;
            default -> 0;
        };
    }

    private record Binding(MethodHandle capability, Actions actions) {}

    private static Binding bind() {
        if (!ModList.get().isLoaded("parcool")) return null;
        try {
            Class<?> state = Class.forName("com.alrex.parcool.common.capability.Parkourability");
            Class<?> action = Class.forName("com.alrex.parcool.common.action.Action");
            MethodHandle capability = MethodHandles.publicLookup()
                    .findStatic(state, "get", MethodType.methodType(state, Player.class))
                    .asType(MethodType.methodType(Object.class, Player.class));
            return new Binding(capability, Actions.resolve(state, action));
        } catch (ReflectiveOperationException | LinkageError error) {
            LogUtils.getLogger().warn("[battlecraft] ParCool action API unavailable", error);
            return null;
        }
    }
}
