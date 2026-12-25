package com.persiki84.battlecraft.parcool;

import org.junit.Test;

import static org.junit.Assert.*;

public class ParkourActionsTest {
    private static int action(String name) {
        return ParkourActions.flag("com.alrex.parcool.common.action.impl." + name);
    }

    @Test
    public void changingViewDoesNotReleaseHandsDuringLongHold() {
        for (String hold : new String[]{"ClingToCliff", "HangDown", "ClimbPoles", "RideZipline"}) {
            for (int tick = 0; tick < 1200; tick++) {
                int state = action(hold) | (tick % 2 == 0 ? action("QuickTurn") : 0);
                assertTrue(ParkourActions.blocksFire(state, true, false));
                assertFalse(ParkourActions.blocksFire(state, false, true));
            }
            assertFalse(ParkourActions.blocksFire(0, true, true));
        }
    }

    @Test
    public void dodgeAndHolsterAreIndependent() {
        int dodge = action("Dodge");
        assertTrue(ParkourActions.blocksFire(dodge, false, true));
        assertFalse(ParkourActions.blocksFire(dodge, true, false));
        assertFalse(ParkourActions.blocksFire(action("FastRun"), true, true));
        assertTrue(ParkourActions.blocksFire(action("HangDown") | dodge, true, false));
        assertFalse(ParkourActions.blocksFire(action("ClingToCliff") | dodge, false, false));
    }
}
