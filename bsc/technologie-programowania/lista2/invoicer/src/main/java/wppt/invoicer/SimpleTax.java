package wppt.invoicer;

public class SimpleTax implements TaxMaster{
    @Override
    public String tax(int id){
        return "vat 23%";
    }
    @Override
    public float taxedPrice(int id, float unitPrice, float quantity){
        return Math.round(100.0f * 1.23f * unitPrice * quantity)/100.0f;
    }
}
