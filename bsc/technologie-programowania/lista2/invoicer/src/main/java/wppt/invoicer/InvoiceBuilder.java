package wppt.invoicer;
import java.util.ArrayList;

/**
 * Class providing efficient way of creating invoices.
 */
public class InvoiceBuilder {
    /**
     * Used for determining and calculating tax rates.
     */
    private final TaxMaster taxCalculator = new SimpleTax();
    /**
     * List containing Items that are to be added to the invoice.
     */
    private ArrayList<Item> items = new ArrayList<>();
    /**
     * Create and add to the list of items new item with given.
     * item's data expanded with tax name(s) and totalPrice
     * after applying taxes
     * @param item item that should be appended to the invoice being built.
     */
    public void addItem(final Item item) {
        // This method utilizes item's data and taxCalculator to create and add
        // item with tax(es) names and taxed total price
        items.add(new Item(item.getId(), item.getName(), item.getUnitPrice(),
                item.getQuantity(), item.getQuantitySpecifier(),
                taxCalculator.tax(item.getId()),
                taxCalculator.taxedPrice(item.getId(),
                        item.getUnitPrice(), item.getQuantity())));
    }
    /**
     * Creates invoice based on item list.
     * @param nip customer's nip.
     * @param name customer's name.
     * @param lastName customer's last name.
     * @param address customer's address.
     * @param date Date of creation
     * @return Invoice for customer with items from items.
     */
    public Invoice createInvoice(final String nip, final String name,
                                 final String lastName, final String address,
                                 final String date) {
        return new Invoice(items, nip, name, lastName, address, date);
    }

    /**
     * Creates invoice baseed on customer data.
     * @param customer customer
     * @param date arbitrary date
     * @return Invoice containing customer items data
     */
    public Invoice createInvoice(final Customer customer, final String date) {
        return new Invoice(customer, items, date);
    }

    /**
     * Flushes item list.
     */
    public void flushItems() {
        items = new ArrayList<>();
    }
}
