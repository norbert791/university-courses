package wppt.invoicer;

import java.util.ArrayList;

public class MyManager implements CustomerManager{
    private ArrayList<Customer> customers = new ArrayList<>();
    private Customer selectedCustomer = null;
    private InvoiceBuilder builder = new InvoiceBuilder();

    @Override
    public void addItem(int id, String name, float unitPrice,
                        float quantity, String quantitySpecifier){
        builder.addItem(id, name, unitPrice, quantity, quantitySpecifier);
    }

    @Override
    public void selectCustomer(int index) throws IndexOutOfBoundsException {
            selectedCustomer = customers.get(index);
    }
    @Override
    public void createInvoice(String date) throws NullPointerException{
        if (selectedCustomer == null){
            throw new NullPointerException("No customer selected");
        }
    }
    @Override
    public void createInvoice(String nip, String name, String lastName, String address, String date){
        for (Customer customer : customers) {
            if (nip.equals(customer.getNip())) {
                selectedCustomer = customer;
                customer.addInvoice(builder.createInvoice(customer, date));
                break;
            }
        }
        Customer temp = new Customer(nip, name, lastName, address);
        customers.add(temp);
        selectedCustomer = temp;
        temp.addInvoice(builder.createInvoice(temp, address));
    }

    @Override
    public String[][] getInvoices(int index) throws IndexOutOfBoundsException {
        ArrayList<String[]> temp = new ArrayList<>();
    }
}
