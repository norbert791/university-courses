package wppt.invoicer;

/**
 * Mocking tax calculator at this point.
 */
public class SimpleTax implements TaxMaster {
    @Override
    public String tax(final int id) {
        return "vat 23%";
    }
    @Override
    public float taxedPrice(final int id, final float unitPrice,
                            final float quantity) {
        return Math.round(100.0f * 1.23f * unitPrice * quantity) / 100.0f;
    }
}
