package mps.lista7.zad2;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class MainClass {
    public static void main (String [] args){
        SimulationRepeater repeater = new SimulationRepeater();
        FileWriter resultDump;
        final int k = 50;
        final int maxN = 100000;
        final int delta = 1000;
        File file;
        try {
            String directory = args[0];
            file = new File(directory);
            file.mkdir();
            //System.out.println("here");
            directory += "/";
            for(int d = 2; d < 4; d++) {
                for (int n = 1000; n <= maxN; n += delta) {
                    file = new File(directory + "output" + d + ":" + n);
                    file.createNewFile();
                    resultDump = new FileWriter(file);
                    resultDump.write(repeater.generateResults(n, d, k));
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
