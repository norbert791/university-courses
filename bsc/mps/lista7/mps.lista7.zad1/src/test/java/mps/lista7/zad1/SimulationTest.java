package mps.lista7.zad1;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SimulationTest {
    @Test
    public void generateRecordTest(){
        Simulation tested = new Simulation();
        tested.runSimulation(100);
        SimulationRecord generated = tested.getRecord();
        assertTrue("Issue with Bn", generated.Bn() > 0);
        assertTrue("Issue with Un", generated.Un() > 0);
        assertTrue("Issue with Ln", generated.Ln() > 0);
        assertTrue("Issue with Cn", generated.Cn() > 0);
        assertTrue("Issue with Dn", generated.Dn() > 0);
        assertTrue("Issue with DnSunCn", generated.DnSubCn() > 0);
    }
}
