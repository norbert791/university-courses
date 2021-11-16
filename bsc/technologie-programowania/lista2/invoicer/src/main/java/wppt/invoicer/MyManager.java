package wppt.invoicer;

import java.util.*;

/**
 * Implementation of Customer Manager.
 */
public final class MyManager implements CustomerManager {
    private ArrayList<Customer> customers = new ArrayList<>();
    private Customer selectedCustomer = null;
    private InvoiceBuilder builder = new InvoiceBuilder();

    @Override
    public void addItem(final Item item) {
        builder.addItem(item);
    }

    @Override
    public void selectCustomer(final int index) throws IndexOutOfBoundsException {
            selectedCustomer = customers.get(index);
    }

    @Override
    public void createInvoice(final String date) throws NullPointerException {
        if (selectedCustomer == null) {
            throw new NullPointerException("No customer selected");
        }
        selectedCustomer.addInvoice(builder.createInvoice(selectedCustomer, date));
        builder.flushItems();
    }

    @Override
    public Invoice[] selectedCustomerInvoices()
            throws NullPointerException {
        return selectedCustomer.getInvoices();
    }

    @Override
    public Invoice[] getInvoices() {
        ArrayList<Invoice> result = new ArrayList<>();
        for (Customer customer : customers) {
            result.addAll(Arrays.asList(customer.getInvoices()));
        }
        return result.toArray(new Invoice[0]);
    }

    @Override
    public Customer[] getCustomers() {
        return customers.toArray(new Customer[0]);
    }

    @Override
    public void createInvoice(final Customer newCustomer, final String date) {
        for (Customer customer : customers) {
            if (newCustomer.getNip().equals(customer.getNip())) {
                selectedCustomer = customer;
                createInvoice(date);
                return;
            }
        }
        selectedCustomer = newCustomer;
        customers.add(newCustomer);
        createInvoice(date);
    }

    @Override
    public void flush() {
        builder.flushItems();
    }
}
