package wppt.invoicer;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Shell for user's operations.
 */
public class Terminal {
    private final CustomerManager manager = new MyManager();
    private final UserInterface ui = new MyUI();
    private final DbManager db = new DbManager();
    public final Customer[] getCustomers() {
        return manager.getCustomers();
    }
    public final void addItem(Item item) {
        manager.addItem(item);
    }
    public final Invoice[] getInvoices() throws IndexOutOfBoundsException {
        return manager.getInvoices();
    }
    public final void createInvoice(Customer customer, String date) {
        manager.createInvoice(customer, date);
    }
    public final void run() {
        Terminal terminal = new Terminal();
        ui.initialize(manager);
    }
    public static void main(String[] args) {
        Terminal t = new Terminal();
        t.run();
    }
}
