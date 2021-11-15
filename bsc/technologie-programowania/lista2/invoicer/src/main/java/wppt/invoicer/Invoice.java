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
     * The constructor utilizing customer's raw data
     * @param items Items that are to be added to the Invoice
     * @param nip Nip of the customer
     * @param name Name of the customer
     * @param lastName Last name of the customer
     * @param address Address of the customer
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
    public Invoice(final Customer customer, final ArrayList<Item> items,String date){
        this.items = items.toArray(new Item[0]);
        this.nip = customer.getNip();
        this.name = customer.getName();
        this.lastName = customer.getLastName();
        this.address = customer.getAddress();
        this.date = date;
    }
    private Invoice() { }
    public final Item[] getItems() { return items.clone(); }
    public final String getName() { return name; }
    public final String getLastName() { return lastName; }
    public final String getNip() { return nip; }
    public final String getAddress() { return address; }
    public final String getDate() { return  address; }
    public final String[][] getInfoArray(){
        String[] customerData = new String[]{ "#", nip, name, lastname, address }
    }
}
