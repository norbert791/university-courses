package wppt.invoicer;

public interface TaxMaster {
    public float taxedPrice(int id, float unitPrice, float quantity);
    public String tax(int id);
}
