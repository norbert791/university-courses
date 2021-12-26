package mps.lista7.zad2;

/**
 * Record class used for aggregating result from simulation.
 * @param Bn The first collision (iteration at which an urn with more than one ball occurred at first)
 * @param Un Number of empty urns after n throws
 * @param Ln Max of number of balls in one urn
 * @param Cn The first iteration at which each urn had at least one ball
 * @param Dn The first iteration at which each urn had at least two balls
 * @param DnSubCn Dn - Cn as the name implies (How many iterations were needed' after Cn happened before Dn happened ?)
 */
public record SimulationRecord(int Bn, int Un, int Ln, int Cn, int Dn, int DnSubCn) {
    @Override
    public String toString(){
        return Bn + " " + Un + " " + Ln + " " + Cn + " " + Dn + " " + DnSubCn;
    }
}
