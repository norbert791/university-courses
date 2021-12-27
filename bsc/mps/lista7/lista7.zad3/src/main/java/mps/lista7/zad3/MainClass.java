package mps.lista7.zad3;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class MainClass {
    public static void main(String[] args){
        SimulationRepeater repeater = new SimulationRepeater();
        FileWriter resultDump;
        final int maxN = 10000;
        final int delta = 100;
        File file;
        try {
            String directory = args[0];
            file = new File(directory);
            file.mkdir();
            //System.out.println("here");
            directory += "/";
            for(int k = 1; k <= 100 ; k*=10) {
                for (int n = 100; n <= maxN; n += delta) {
                    file = new File(directory + "output" + k + ":" + n);
                    file.createNewFile();
                    resultDump = new FileWriter(file);
                    resultDump.write(repeater.generateResults(n, k));
                    resultDump.close();
                }
            }
        }
        catch (IOException e){
            System.out.println("Failed to open/create file");
            System.out.println(e.getMessage());
        }
        catch (IndexOutOfBoundsException e){
            System.out.println("Directory for simulation results required. Please provide it as program's argument");
        }

    }
}
