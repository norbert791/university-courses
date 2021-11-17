package wppt.invoicer;

import java.util.ArrayList;

/**
 * Class storing Customer's data along with his invoices.
 */
public class Customer {
    /**
     * List of all customer's invoices.
     */
    private final ArrayList<Invoice> invoices;
    /**
     * Customer's nip.
     */
    private final String nip;
    /**
     * Customer's name.
     */
    private final String name;
    /**
     * Customer's lastName.
     */
    private final String lastName;
    /**
     * Customer's address.
     */
    private final String address;

    /**
     * The only legal constructor.
     * @param nip Customer's nip
     * @param name Customer's name
     * @param lastName Customer's LastName
     * @param address Customer's address
     */
    public Customer(final String nip, final String name,
                    final String lastName, final String address) {
        invoices = new ArrayList<>();
        this.nip = nip;
        this.name = name;
        this.lastName = lastName;
        this.address = address;
    }

    /**
     * Getter.
     * @return customer's name
     */
    public String getName() {
        return name;
    }

    /**
     * Getter.
     * @return customer's last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Getter.
     * @return customer's nip
     */
    public String getNip() {
        return nip;
    }

    /**
     * Getter.
     * @return customer's address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Add invoice to this customer's invoice list.
     * @param invoice invoice to be assigned
     */
    public void addInvoice(final Invoice invoice) {
        invoices.add(invoice);
    }

    /**
     * Return Array of all invoices.
     * @return array containing all invoices
     */
    public Invoice[] getInvoices() {
        return invoices.toArray(new Invoice[0]);
    }
}
