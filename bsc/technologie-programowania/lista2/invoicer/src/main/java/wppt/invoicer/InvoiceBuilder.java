package wppt.invoicer;
import java.util.ArrayList;

/**
 * Class providing efficient way of creating invoices.
 */
public class InvoiceBuilder {
    /**
     * Used for determining and calculating tax rates.
     */
    private TaxMaster taxCalculator; //TODO add taxCalculator
    /**
     * List containing Items that are to be added to the invoice.
     */
    private ArrayList<Item> items;

    /**
     * Adds item to the invoice that is currently built.
     * @param id Item id
     * @param name name of the item/service
     * @param unitPrice price for unity
     * @param quantity the quantity of item's units
     * @param quantitySpecifier the type of quantity, e.g. kg, m.
     */
    public void addItem(final int id, final String name, final float unitPrice,
                        final float quantity, final String quantitySpecifier) {
        items.add(new Item(id, name, unitPrice, quantity,
                quantitySpecifier, taxCalculator.tax(id),
                taxCalculator.taxedPrice(id)));
    }
    public void removeItem(int index) throws IndexOutOfBoundsException {
        items.remove(index);}

    /**
     * Creates invoice based on item list.
     * @param nip customer's nip.
     * @param name customer's name.
     * @param lastName customer's last name.
     * @param address customer's address.
     * @return Invoice for customer with items from items.
     */
    public Invoice createInvoice(final String nip, final String name,
                                 final String lastName, final String address, final String date) {
        return new Invoice(items, nip, name, lastName, address, date);
    }
    public Invoice createInvoice(final Customer customer, final String date){
        return new Invoice(customer,items,date);
    }
}
