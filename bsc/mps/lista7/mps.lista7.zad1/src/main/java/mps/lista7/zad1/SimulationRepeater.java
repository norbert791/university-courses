package mps.lista7.zad1;

public final class SimulationRepeater {
    private Simulation simulation = new Simulation();
    public String generateResults(int n, int k) {
        StringBuilder result =  new StringBuilder();
        for (int i = 0; i < k ; i++) {
            simulation.runSimulation(n);
            result.append(simulation.getRecord());
            result.append("\n");
        }
        return result.toString();
    }
}
