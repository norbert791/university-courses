package wppt.invoicer;

/**
 * Class containing item information.
 */
public class Item {
    /**
     * id of item, used to match with tax calculator.
     */
    private final int id;
    /**
     * name of product/service.
     */
    private final String name;
    /**
     * Price of the unit.
     */
    private final float unitPrice;
    /**
     * quantity of the unity.
     */
    private final float quantity;
    /**
     * Specifier of the unit's quantity e.g. kg, count.
     */
    private final String quantitySpecifier;
    /**
     * Arbitrary tax(es) rate(s) (provided by tax calculator in most cases).
     */
    private final String tax;
    /**
     * Total price: Quantity * product - taxes.
     */
    private final float totalPrice;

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
                 final float quantity, final String quantitySpecifier,
                final String tax, final float totalPrice) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.quantitySpecifier = quantitySpecifier;
        this.tax = tax;
        this.totalPrice = totalPrice;
    }
    Item(final int id, final String name, final float unitPrice,
         final float quantity, final String quantitySpecifier) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.quantitySpecifier = quantitySpecifier;
        this.tax = "None";
        this.totalPrice = quantity * unitPrice;
    }

    /**
     * Getter.
     * @return Item id
     */
    public final int getId() {
        return id; }

    /**
     * Getter.
     * @return name of product / service
     */
    public final String getName() {
        return name; }

    /**
     * Getter.
     * @return Price for unit for the product / service
     */
    public final float getUnitPrice() {
        return unitPrice; }

    /**
     * Getter.
     * @return Quantity of service
     */
    public final float getQuantity() {
        return quantity; }

    /**
     * Getter.
     * @return The specifier of quantity i.e. kg
     */
    public final String getQuantitySpecifier() {
        return quantitySpecifier; }

    /**
     * Getter.
     * @return Tax(es) name(s)
     */
    public final String getTax() {
        return tax; }

    /**
     * Getter.
     * @return Quantity * unitPrice + tax(es).
     */
    public final float getTotalPrice() {
        return totalPrice; }

}
