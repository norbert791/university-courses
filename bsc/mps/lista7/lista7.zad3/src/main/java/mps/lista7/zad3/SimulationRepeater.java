package mps.lista7.zad3;

public class SimulationRepeater {
    private Simulation sim = new Simulation();
    public String generateResults(int n, int k) {
        String result = "";
        for (int i = 0; i < k; i++){
            result = sim.runSimulation(n).toString() + "\n";
        }
        return result;
    }
}
