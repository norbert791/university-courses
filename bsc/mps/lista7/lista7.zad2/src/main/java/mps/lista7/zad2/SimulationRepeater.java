package mps.lista7.zad2;

public final class SimulationRepeater {
    private final Simulation simulation = new Simulation();
    public String generateResults(int n, int d, int k) {
        StringBuilder result =  new StringBuilder();
        for (int i = 0; i < k ; i++) {
            simulation.runSimulation(n, d);
            result.append(simulation.getRecord());
            result.append("\n");
        }
        return result.toString();
    }
}
