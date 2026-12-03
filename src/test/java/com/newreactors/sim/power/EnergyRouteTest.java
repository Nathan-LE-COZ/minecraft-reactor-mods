package com.newreactors.sim.power;

import com.newreactors.sim.power.EnergyRoute.Node;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EnergyRouteTest {

    @Test
    public void chaineCompleteParConduits() {
        assertTrue(EnergyRoute.canDeliver(Node.TURBINE, Node.SHAFT, Node.ALTERNATOR));
        assertTrue(EnergyRoute.canDeliver(Node.ALTERNATOR, Node.HV, Node.SUBSTATION));
        assertTrue(EnergyRoute.canDeliver(Node.SUBSTATION, Node.LV, Node.CONSUMER));
        assertTrue(EnergyRoute.canDeliver(Node.SUBSTATION, Node.LV, Node.BATTERY));
        assertTrue(EnergyRoute.canDeliver(Node.BATTERY, Node.LV, Node.CONSUMER));
    }

    @Test
    public void aucunRaccourci() {
        assertFalse(EnergyRoute.canDeliver(Node.TURBINE, Node.LV, Node.CONSUMER));
        assertFalse(EnergyRoute.canDeliver(Node.TURBINE, Node.SHAFT, Node.SUBSTATION));
        assertFalse(EnergyRoute.canDeliver(Node.ALTERNATOR, Node.LV, Node.CONSUMER));
        assertFalse(EnergyRoute.canDeliver(Node.ALTERNATOR, Node.HV, Node.CONSUMER));
        assertFalse(EnergyRoute.canDeliver(Node.SUBSTATION, Node.HV, Node.CONSUMER));
        assertFalse(EnergyRoute.canDeliver(Node.BATTERY, Node.HV, Node.SUBSTATION));
        assertFalse(EnergyRoute.canFeed(Node.TURBINE, Node.CONSUMER));
        assertFalse(EnergyRoute.canFeed(Node.ALTERNATOR, Node.CONSUMER));
    }

    @Test
    public void batterieNeRechargePasUneBatterie() {
        assertFalse(EnergyRoute.canDeliver(Node.BATTERY, Node.LV, Node.BATTERY));
        assertFalse(EnergyRoute.canFeed(Node.BATTERY, Node.BATTERY));
    }

    @Test
    public void maillonsCollesToujoursPermis() {
        assertTrue(EnergyRoute.canFeed(Node.TURBINE, Node.ALTERNATOR));
        assertTrue(EnergyRoute.canFeed(Node.ALTERNATOR, Node.SUBSTATION));
        assertTrue(EnergyRoute.canFeed(Node.SUBSTATION, Node.CONSUMER));
    }
}
