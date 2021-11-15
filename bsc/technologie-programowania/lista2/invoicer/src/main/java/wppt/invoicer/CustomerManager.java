package wppt.invoicer;

public interface CustomerManager {
    public void selectCustomer(int customerOrderingNumber) throws IndexOutOfBoundsException;
    public void addItem(int id, String name, float unitPrice, float quantity,
                        String quantitySpecifier, String tax, int totalPrice);
    public String[] getInvoices(int customerOrderingNumber) throws IndexOutOfBoundsException;
    public String[] getInvoices();
    public String[] getCustomers();
    public Invoice buildInvoice(String date) throws NullPointerException;
    public Invoice buildInvoice(String nip, String name, String lastName, String address, String date);
}
