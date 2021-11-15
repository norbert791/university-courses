package wppt.invoicer;

public class Terminal {
    private final CustomerManager manager = new MyManager();
    public final Customer[] getCustomers() {
        return manager.getCustomers();
    }
    public final void addItem(Item item) {
        manager.addItem(item);
    }
    public final Invoice[] getInvoices() throws IndexOutOfBoundsException{
        return manager.getInvoices();
    }
    public final Invoice[] getInvoices(int index) throws IndexOutOfBoundsException {
        return manager.getInvoices(index);
    }
   // private void session();
}
