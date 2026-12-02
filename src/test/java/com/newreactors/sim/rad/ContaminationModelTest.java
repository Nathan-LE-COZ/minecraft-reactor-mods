package com.newreactors.sim.rad;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ContaminationModelTest {

    @Test
    public void peakAtCentreZeroAtRadius() {
        assertEquals(ContaminationModel.PEAK_MSV_PER_H, ContaminationModel.rateAt(0), 1e-9);
        assertEquals(0.0, ContaminationModel.rateAt(ContaminationModel.RADIUS_BLOCKS), 1e-9);
        assertEquals(0.0, ContaminationModel.rateAt(-1), 1e-9);
    }

    @Test
    public void linearFalloff() {
        double half = ContaminationModel.rateAt(ContaminationModel.RADIUS_BLOCKS / 2);
        assertEquals(ContaminationModel.PEAK_MSV_PER_H / 2, half, 1e-9);
    }
}
