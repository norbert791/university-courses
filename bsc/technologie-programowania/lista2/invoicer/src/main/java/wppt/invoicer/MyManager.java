package wppt.invoicer;

import java.util.ArrayList;

public class MyManager implements CustomerManager{
    private ArrayList<Customer> customers = new ArrayList<>();
    private Customer selectedCustomer = null;
    private InvoiceBuilder builder = new InvoiceBuilder();

    @Override
    public void addItem(int id, String name, float unitPrice,
                        float quantity, String quantitySpecifier,
                        String tax, int totalPrice) {
        builder.addItem(id, name, unitPrice, quantity, quantitySpecifier);
    }

    @Override
    public void selectCustomer(int customerOrderingNumber) throws IndexOutOfBoundsException {
            selectedCustomer = customers.get(customerOrderingNumber);
    }
    @Override
    public Invoice buildInvoice(String date) throws NullPointerException{
        if (selectedCustomer == null){
            throw new NullPointerException("No customer selected");
        }
        return builder.createInvoice(selectedCustomer.getNip(), selectedCustomer.getName(),
                selectedCustomer.getLastName(), selectedCustomer.getAddress(), date);
    }
    @Override
    public Invoice buildInvoice(String nip, String name, String lastName, String address, String date){
        for (Customer customer : customers) {
            if (nip.equals(customer.getNip())){
                selectedCustomer = customer;
                return buildInvoice(date);
            }
        }
        Customer temp = new Customer(nip, name, lastName, address);
        customers.add(temp);
        return buildInvoice(date);
    }
    @Override
    public String[] getInvoices(int orderingNumber) throws IndexOutOfBoundsException {
        Customer temp = customers.get(orderingNumber);
        temp.showData();
    }
}
