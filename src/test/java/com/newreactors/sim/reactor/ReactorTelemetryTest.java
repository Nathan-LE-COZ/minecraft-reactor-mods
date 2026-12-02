package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ReactorTelemetryTest {

    @Test
    public void keffNulSansCombustible() {
        assertEquals(0.0, ReactorTelemetry.kEff(false, 1, 0, 0, 1, true), 1e-12);
    }

    @Test
    public void keffSousCritiqueBarresInsereesOuArret() {
        assertEquals(ReactorTelemetry.K_SUBCRITICAL, ReactorTelemetry.kEff(true, 1, 0, 1, 1, true), 1e-12);
        assertEquals(ReactorTelemetry.K_SUBCRITICAL, ReactorTelemetry.kEff(true, 1, 0, 0, 1, false), 1e-12);
    }

    @Test
    public void keffSurcritiqueBarresRetirees() {
        double k = ReactorTelemetry.kEff(true, 1, 0, 0, 1, true);
        assertEquals(ReactorTelemetry.K_SUBCRITICAL + ReactorTelemetry.K_SPAN, k, 1e-12);
        assertTrue(k > 1.0);
        assertTrue(ReactorTelemetry.kEff(true, 1, 0, 0, 0.5, true) < k); // le bore baisse k_eff
    }

    @Test
    public void puissanceThermiqueMk3OrdreEpr() {
        assertEquals(4500.0, ReactorTelemetry.thermalMw(ReactorTier.MK3.maxRf), 1e-6);
        assertEquals(0.0, ReactorTelemetry.thermalMw(-10), 1e-12);
    }

    @Test
    public void temperatureBornes() {
        assertEquals(20.0, ReactorTelemetry.coreTemperature(0), 1e-9);
        assertEquals(2820.0, ReactorTelemetry.coreTemperature(100), 1e-9);
        assertEquals(2820.0, ReactorTelemetry.coreTemperature(150), 1e-9);
    }

    @Test
    public void pressionFroideNominaleSurpression() {
        assertEquals(1.0, ReactorTelemetry.pressure(ReactorTier.MK3, 0, true), 1e-9);
        assertEquals(155.0, ReactorTelemetry.pressure(ReactorTier.MK3, 50, true), 1e-9);
        assertEquals(310.0, ReactorTelemetry.pressure(ReactorTier.MK3, 100, true), 1e-9);
        assertEquals(70.0, ReactorTelemetry.pressure(ReactorTier.MK3, 50, false), 1e-9);
        assertEquals(65.0, ReactorTelemetry.pressure(ReactorTier.MK1, 50, false), 1e-9); // pas de pressuriseur MK1
    }

    @Test
    public void facteurRefroidissement() {
        assertEquals(0.0, ReactorTelemetry.coolantFactor(ReactorTier.MK1, false, true), 1e-12);
        assertEquals(1.0, ReactorTelemetry.coolantFactor(ReactorTier.MK2, true, false), 1e-12);
        assertEquals(ReactorTelemetry.NO_PRESSURIZER_COOLING, ReactorTelemetry.coolantFactor(ReactorTier.MK3, true, false), 1e-12);
        assertEquals(1.0, ReactorTelemetry.coolantFactor(ReactorTier.MK3, true, true), 1e-12);
    }
}
