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
     * The only allowed constructor.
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
    private Invoice() { }

    public final Item[] getItems() { return items.clone(); }
    public final String getName() { return name; }
    public final String getLastName() { return lastName; }
    public final String getNip() { return nip; }
    public final String getAddress() { return address; }
    public final String getDate() { return  address; }

    /**
     * Return String containing all the invoice's data
     * @return String with  invoice's data
     */
    public final String[] getInvoiceString(){
        ArrayList<String> result = new ArrayList<>();
        result.add(nip + "|" + name + "|" +
                lastName + "|" + address + date);
        for(Item item : items){
            result.add(item.getItemString());
        }
        return result.toArray(new String[0]);
    }
}
