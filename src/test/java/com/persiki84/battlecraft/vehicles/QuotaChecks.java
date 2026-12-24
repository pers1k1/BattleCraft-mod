package com.persiki84.battlecraft.vehicles;

import java.nio.file.Path;
import java.util.UUID;

import static com.persiki84.battlecraft.mode.RegressionChecks.check;

public final class QuotaChecks {
    public static void run(Path directory) {
        UUID id = UUID.randomUUID();
        Path file = directory.resolve("vehicles.dat");
        VehicleQuota.open(file);
        VehicleQuota.record(id, "red", VehicleClass.AIR);
        VehicleQuota.clear();
        VehicleQuota.open(file);
        check(VehicleQuota.used("red", VehicleClass.AIR) == 1, "unloaded vehicle");
        VehicleQuota.record(id, "red", VehicleClass.AIR);
        check(VehicleQuota.used("red", VehicleClass.AIR) == 1, "loaded twice");
        VehicleQuota.record(id, "blue", VehicleClass.ARMED);
        check(VehicleQuota.used("red", VehicleClass.AIR) == 0, "repacked");
        VehicleQuota.release(id);
        VehicleQuota.open(file);
        check(VehicleQuota.used("blue", VehicleClass.ARMED) == 0, "destroyed");
        VehicleQuota.clear();
    }
}
