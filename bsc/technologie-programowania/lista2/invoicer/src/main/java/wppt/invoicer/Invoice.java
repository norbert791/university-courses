package wppt.invoicer;
import java.util.ArrayList;

/**
 * Fully-immutable class representing invoice.
 */
public class Invoice {
    /**
     * IMMUTABLE list of the items.
     */
    private Item[] items;
    /**
     * Immutable nip.
     */
    private String nip;
    /**
     * Immutable name.
     */
    private String name;
    /**
     * Immutable last name.
     */
    private String lastName;
    /**
     * Immutable address.
     */
    private String address;
    /**
     * Immutable date.
     */
    private String date;
    /**
     * The constructor utilizing customer's raw data.
     * @param items Items that are to be added to the Invoice
     * @param nip Nip of the customer
     * @param name Name of the customer
     * @param lastName Last name of the customer
     * @param address Address of the customer
     * @param date Date of issue
     */
    public Invoice(final ArrayList<Item> items, final String nip,
                   final String name,
                   final String lastName, final String address, final String date) {
        this.items = items.toArray(new Item[0]);
        this.nip = nip;
        this.name = name;
        this.lastName = lastName;
        this.address = address;
        this.date = date;
    }

    /**
     * The constructor utilizing customer's object data
     * @param customer Customer whose data will be included in the Invoice
     * @param items Customer's items
     * @param date The date of transaction, given in arbitrary format
     */
    public Invoice(final Customer customer, final ArrayList<Item> items, final String date) {
        this.items = items.toArray(new Item[0]);
        this.nip = customer.getNip();
        this.name = customer.getName();
        this.lastName = customer.getLastName();
        this.address = customer.getAddress();
        this.date = date;
    }
    private Invoice() { }

    /**
     * Getter.
     * @return Copy of item list of this invoice items
     */
    public final Item[] getItems() {
        return items.clone(); }

    /**
     * Getter.
     * @return String containing customer's name
     */
    public final String getName() {
        return name; }

    /**
     * Getter.
     * @return string containing customer's last name
     */
    public final String getLastName() {
        return lastName; }

    /**
     * Getter.
     * @return string containing nip
     */
    public final String getNip() {
        return nip; }

    /**
     * Getter.
     * @return string containing customer's adcress
     */
    public final String getAddress() {
        return address; }

    /**
     * Getter.
     * @return string containing customer's date in arbitrary format.
     */
    public final String getDate() {
        return  date; }
}
