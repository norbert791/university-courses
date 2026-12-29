package wppt.invoicer;

/**
 * Interface for calculating taxes.
 */
public interface TaxMaster {
    /**
     * Calculates item's total price.
     * @param id item id
     * @param unitPrice price for unit
     * @param quantity quantity for item
     * @return total taxed price of the item
     */
     float taxedPrice(int id, float unitPrice, float quantity);

    /**
     * Arbitrary tax name.
     * @param id item id
     * @return tax(es) names
     */
     String tax(int id);
}
