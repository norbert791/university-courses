package wppt.invoicer;

public class Item {
    /**
     * id of item, used to match with tax calculator.
     */
    private int id;
    /**
     * name of product/service.
     */
    private String name;
    /**
     * Price of the unit.
     */
    private float unitPrice;
    /**
     * quantity of the unity.
     */
    private float quantity;
    /**
     * Specifier of the unit's quantity e.g. kg, count.
     */
    private String quantitySpecifier;
    /**
     * Arbitrary tax(es) rate(s) (provided by tax calculator in most cases).
     */
    private String tax;
    /**
     * Total price: Quantity * product - taxes.
     */
    private float totalPrice;
    private Item() { }

    /**
     * The only constructor.
     * @param id id of item, used to match with tax calculator
     * @param name name of product/service
     * @param unitPrice Price of the unit
     * @param quantity quantity of the unity
     * @param quantitySpecifier Specifier of the unit's quantity e.g. kg, count
     * @param tax The tax(es) rate, given in arbitrary measure by tax calculator
     * @param totalPrice The total price of the item.
     */
    public Item(final int id, final String name, final float unitPrice,
                 final float quantity, final String quantitySpecifier, final String tax, final float totalPrice) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.quantitySpecifier = quantitySpecifier;
        this.tax = tax;
        this.totalPrice = totalPrice;
    }
    Item(final int id, final String name, final float unitPrice,
         final float quantity, final String quantitySpecifier){
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.quantitySpecifier = quantitySpecifier;
        this.tax = "None";
        this.totalPrice = quantity * unitPrice;
    }
    public final int getId() { return id; }
    public final String getName() { return name; }
    public final float getUnitPrice() { return unitPrice; }
    public final float getQuantity() { return quantity; }
    public final String getQuantitySpecifier() { return quantitySpecifier; }
    public final String getTax() { return tax; }
    public final float getTotalPrice() { return totalPrice; }

    /**
     * Return string containing all item data packed
     * @return String with all item's data
     */
    public final String getItemString(){
        return String.valueOf(id) + "|" + name + "|" + String.valueOf(unitPrice)
                + "|" + String.valueOf(quantity) + String.valueOf(quantitySpecifier) + "|"
                + tax + "|" + String.valueOf(totalPrice);

    }
    public final String[] getInfoArray(){
        String[] result = new String[]{String.valueOf(id), name, String.valueOf(unitPrice),
                String.valueOf(quantity), quantitySpecifier, tax, String.valueOf(totalPrice)};
        return result;
    }
}
