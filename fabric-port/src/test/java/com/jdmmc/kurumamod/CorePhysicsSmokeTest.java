package com.jdmmc.kurumamod;

import com.jdmmc.kurumamod.physics.CarInput;
import com.jdmmc.kurumamod.physics.CarPhysics;
import com.jdmmc.kurumamod.physics.CarSpec;
import com.jdmmc.kurumamod.physics.CarState;
import com.jdmmc.kurumamod.physics.GroundContact;
import com.jdmmc.kurumamod.physics.Wheel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Headless regression smoke test for the real upstream physics core.
 * This does not replace an in-game Fabric entity/client test.
 */
final class CorePhysicsSmokeTest {
    @Test
    void defaultCarCanAdvanceOnFlatGroundWithoutNonFiniteState() {
        CarSpec spec = CarSpec.DEFAULT;
        CarState state = new CarState();
        GroundContact ground = new GroundContact();
        for (Wheel wheel : Wheel.VALUES) {
            ground.set(wheel, 0.0);
        }

        CarInput throttle = CarInput.analog(0.65, 0.0, 0.0, false, false, false);
        // 400 x 12.5 ms physics substeps = 5 seconds of simulated time.
        for (int i = 0; i < 400; i++) {
            CarPhysics.step(spec, state, ground, 0.0125, throttle);
        }

        assertTrue(Double.isFinite(state.forwardSpeed), "forward speed must remain finite");
        assertTrue(Double.isFinite(state.lateralSpeed), "lateral speed must remain finite");
        assertTrue(Double.isFinite(state.yaw), "yaw must remain finite");
        assertTrue(Double.isFinite(state.pitch), "pitch must remain finite");
        assertTrue(Double.isFinite(state.roll), "roll must remain finite");
        for (Wheel wheel : Wheel.VALUES) {
            assertTrue(Double.isFinite(state.wheelLoad[wheel.ordinal()]),
                    "wheel load must remain finite for " + wheel);
            assertTrue(Double.isFinite(state.suspensionLength[wheel.ordinal()]),
                    "suspension length must remain finite for " + wheel);
        }
    }
}
