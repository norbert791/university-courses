package mps.lista7.zad3;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class SimulationTest {
    @Test
    public void insertionSortTest() {
        Simulation sim = new Simulation();
        SimulationRecord result = sim.runSimulation(100);
        assertTrue(result.size() == 100);
        assertTrue(result.numberOfComparisons() > 0);
        assertTrue(result.numberOfSwaps() >= 0);
        assertTrue(result.timeOfExecution().toMillis() >= 0);
    }
}
