package wppt.invoicer;

import java.util.ArrayList;

/**
 * Class storing Customer's data along with his invoices
 */
public class Customer {
    /**
     * List of all customer's invoices.
     */
    private ArrayList<Invoice> invoices;
    /**
     * Customer's nip.
     */
    private String nip;
    /**
     * Customer's name.
     */
    private String name;
    /**
     * Customer's lastName.
     */
    private String lastName;
    /**
     * Customer's address.
     */
    private String address;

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
    private Customer() { }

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

    /**
     * Shows all data in single String devided with '|'
     * @return single String containing all the invoice's data
     */
    public String showData() {
        return nip + "|" + name + "|" + lastName + "|" + address;
    }
    public String[] showInvoices{
        ArrayList<String>result = new ArrayList<>();
        for(Invoice invoice : invoices ){
            result.add(invoice.getInvoiceString());
        }
    }
}
