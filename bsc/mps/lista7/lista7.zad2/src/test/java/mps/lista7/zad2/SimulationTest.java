package mps.lista7.zad2;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SimulationTest {
    @Test
    public void generateRecordTest(){
        Simulation tested = new Simulation();
        tested.runSimulation(100, 2);
        SimulationRecord generated = tested.getRecord();
        assertTrue("Issue with Bn", generated.Bn() > 0);
        assertTrue("Issue with Un", generated.Un() > 0);
        assertTrue("Issue with Ln", generated.Ln() > 0);
        assertTrue("Issue with Cn", generated.Cn() > 0);
        assertTrue("Issue with Dn", generated.Dn() > 0);
        assertTrue("Issue with DnSunCn", generated.DnSubCn() > 0);
        tested.runSimulation(100, 3);
        generated = tested.getRecord();
        assertTrue("Issue with Bn", generated.Bn() > 0);
        assertTrue("Issue with Un", generated.Un() > 0);
        assertTrue("Issue with Ln", generated.Ln() > 0);
        assertTrue("Issue with Cn", generated.Cn() > 0);
        assertTrue("Issue with Dn", generated.Dn() > 0);
        assertTrue("Issue with DnSunCn", generated.DnSubCn() > 0);
    }
}
