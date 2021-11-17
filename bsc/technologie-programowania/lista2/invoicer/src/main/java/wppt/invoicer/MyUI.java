package wppt.invoicer;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * UI implementation.
 */
public final class MyUI implements UserInterface{

    DataBaseManager db;
    Terminal terminal;
    Screen screen;
    BasicWindow window;
    MultiWindowTextGUI gui;
    CustomerManager cm;
    MyUI(){
        try {
            terminal = new DefaultTerminalFactory().createTerminal();
            screen = new TerminalScreen(terminal);
            screen.startScreen();
            window = new BasicWindow();
            gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                    new EmptySpace(TextColor.ANSI.BLUE));
        }
        catch (IOException e) {
            System.out.println("Failed to initialized the window");
        }
    }
    private class InvoicePanel extends Panel {
        InvoicePanel(Invoice invoice) {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<String>("L.porz.","Id", "Nazwa",
                    "Cena za jednostke", "Ilosc", "Rodzaj Ilosci", "Podatek","Cena calkowita Netto");
            Item[] temp = invoice.getItems();
            for (int i = 0; i < temp.length; i++){
                table.getTableModel().addRow(String.valueOf(i + 1), String.valueOf(temp[i].getId()),
                        temp[i].getName(), String.valueOf(temp[i].getUnitPrice()),
                        String.valueOf(temp[i].getQuantity()), temp[i].getQuantitySpecifier(),
                        temp[i].getTax(),String.valueOf(temp[i].getTotalPrice()));
            }
            Table<String> customer = new Table<String>("NIP", "Imie", "Nazwisko", "Adres", "Data");
            customer.getTableModel().addRow(invoice.getNip(), invoice.getName(),
                    invoice.getLastName(), invoice.getAddress(), invoice.getDate());
            this.addComponent(customer);
            this.addComponent(table);
        }
    }
    private class ItemPrompt extends Panel{
        ItemPrompt(CustomerManager cm){
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Panel tags = new Panel();
            tags.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            tags.addComponent(new Label("id\t"));
            tags.addComponent(new Label("Nazwa\t"));
            tags.addComponent (new Label("Cena za jednostke\t"));
            tags.addComponent(new Label("Ilosc\t"));
            tags.addComponent(new Label("Rodzaj jednostki\t"));
            Panel fields = new Panel();
            fields.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            fields.addComponent(id);
            fields.addComponent(name);
            fields.addComponent(unitPrice);
            fields.addComponent(quantity);
            fields.addComponent(quantitySpecifier);
            this.addComponent(tags);
            this.addComponent(fields);
            new Button("Dodaj!", new Runnable() {
                @Override
                public void run() {
                    Item item = new Item(Integer.parseInt(id.getText()),name.getText(),
                            Float.parseFloat(unitPrice.getText()),
                            Float.parseFloat(quantity.getText()),quantitySpecifier.getText());
                    cm.addItem(item);
                    id.setText("");
                    name.setText("");
                    unitPrice.setText("");
                    quantity.setText("");
                    quantitySpecifier.setText("");
                }
            }).addTo(this);
        }
        final TextBox id = new TextBox().setValidationPattern(Pattern.compile("[0-9]*"));
        final TextBox name = new TextBox();
        final TextBox unitPrice = new TextBox().setValidationPattern(Pattern.compile("^([+-]?\\d*\\.?\\d*)$"));
        final TextBox quantity = new TextBox().setValidationPattern(Pattern.compile("^([+-]?\\d*\\.?\\d*)$"));
        final TextBox quantitySpecifier = new TextBox();
    }
    private class CustomerPrompt extends Panel{
        CustomerPrompt(CustomerManager cm){
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Panel tags = new Panel();
            tags.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            tags.addComponent(new Label("NIP\t"));
            tags.addComponent(new Label("Imie\t"));
            tags.addComponent (new Label("Nazwiskot"));
            tags.addComponent(new Label("Adres\t"));
            tags.addComponent(new Label("Data"));
            Panel fields = new Panel();
            fields.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            fields.addComponent(nip);
            fields.addComponent(name);
            fields.addComponent(lastName);
            fields.addComponent(address);
            fields.addComponent(date);
            this.addComponent(tags);
            this.addComponent(fields);
            new Button("Dodaj!", new Runnable() {
                @Override
                public void run() {
                    Customer customer = new Customer(nip.getText(),name.getText(),
                            lastName.getText(),address.getText());
                    cm.createInvoice(customer, date.getText());
                    CustomerPrompt.this.removeAllComponents();
                    CustomerPrompt.this.addComponent(new Label("Dodano fakture"));
                }
            }).addTo(this);
        }
        final TextBox nip = new TextBox().setValidationPattern(Pattern.compile("[0-9]*"));
        final TextBox name = new TextBox();
        final TextBox lastName = new TextBox();
        final TextBox address = new TextBox();
        final TextBox date = new TextBox();
    }
    private class MainMenu extends Panel{
        MainMenu(){
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            this.addComponent(new Button("Add Item", new Runnable (){
                @Override
                public void run() {
                    addItem(cm);
                }
            }));
            this.addComponent(new Button("Print Customers", new Runnable() {
                @Override
                public void run() {
                    printCustomers(cm);
                }
            }));
            this.addComponent(new Button("Print Invoice", new Runnable() {
                @Override
                public void run() {
                    printInvoices(cm);
                }
            }));
            this.addComponent(new Button("Print selected invoices", new Runnable() {
                @Override
                public void run() {
                    printSelectedInvoices(cm);
                }
            }));
            this.addComponent(new Button("Add invoice to selected customer", new Runnable() {
                @Override
                public void run() {
                    addInvoice(cm);
                }
            }));
            this.addComponent(new Button("Create new Invoice", new Runnable() {
                @Override
                public void run() {
                    createInvoice(cm);
                }
            }));
            this.addComponent(new Button("Flush Item list", new Runnable() {
                @Override
                public void run() {
                    cm.flush();
                }
            }));
            this.addComponent(new Button("Create DataBase", new Runnable() {
                @Override
                public void run() {
                    cm.flush();
                }
            }));
            this.addComponent(new Button("Flush Item list", new Runnable() {
                @Override
                public void run() {
                    cm.flush();
                }
            }));
            this.addComponent(new Button("Exit", new Runnable() {
                @Override
                public void run() {
                    System.exit(0);
                }
            }));
        }
    }
    @Override
    public void printInvoices(CustomerManager cm){
        Panel panel = new Panel();
        panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        for (Invoice invoice : cm.getInvoices()) {
            panel.addComponent(new InvoicePanel(invoice));
        }
        printWindow(panel);
    }
    @Override
    public void printCustomers(CustomerManager cm){
        Customer[] customers = cm.getCustomers();
        String selectedCustomerNip;
        try{
            selectedCustomerNip = cm.selectedCustomerInvoices()[0].getNip();
        }
        catch (NullPointerException e){
            selectedCustomerNip = null;
        }
        final String selected = "+++";
        final String notSelected = "---";
        Panel panel = new Panel();
        Table<String> customer = new Table<String>("L. porz.",
                "NIP", "Imie", "Nazwisko", "Adres", "Selected");
        for(int i = 0; i < customers.length; i++) {
            customer.getTableModel().addRow(String.valueOf(i), customers[i].getNip(), customers[i].getName(),
                    customers[i].getLastName(), customers[i].getAddress(),
                    Objects.equals(customers[i].getNip(), selectedCustomerNip) ? "+++" : "---");
        }
        customer.setSelectAction(new Runnable() {
            final int horizontalLength = customer.getTableModel().getColumnCount();
            final int verticalLength = customer.getTableModel().getRowCount();
            @Override
            public void run() {
                for (int i = 0; i < verticalLength; i++)
                    customer.getTableModel().setCell(horizontalLength - 1, i, notSelected);
                customer.getTableModel().setCell(horizontalLength, customer.getSelectedRow(), "selected");
                cm.selectCustomer(Integer.parseInt(customer.getTableModel().
                        getCell(0,customer.getSelectedRow())));
            }
        });
        panel.setLayoutManager(new GridLayout(1));
        panel.addComponent(customer);
        printWindow(panel);

    }
    @Override
    public void addItem(CustomerManager cm) {
        ItemPrompt panel = new ItemPrompt(cm);
        printWindow(panel);

    }
    @Override
    public void createInvoice(CustomerManager cm) {
        CustomerPrompt c = new CustomerPrompt(cm);
        printWindow(c);
    }
    @Override
    public void addInvoice(CustomerManager cm){
        CustomerPrompt p = new CustomerPrompt(cm);
        printWindow(p);
    }
    @Override
    public void printSelectedInvoices(CustomerManager cm){
        Panel panel = new Panel();
        panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        for (Invoice invoice : cm.selectedCustomerInvoices()) {
            panel.addComponent(new InvoicePanel(invoice));
        }
        printWindow(panel);
    }

    private void showMenu(){
        gui.removeWindow(window);
        window = new BasicWindow();
        window.setComponent(new MainMenu());
        gui.addWindowAndWait(window);
    }
    private void printWindow(Panel panel){
        BasicWindow t = new BasicWindow();
        t.setCloseWindowWithEscape(true);
        t.setComponent(panel);
        gui.addWindow(t);
    }
    @Override
    public MyUI initialize(CustomerManager cm){
        System.out.println("here");
        this.cm = cm;
        System.out.println("here");
        showMenu();
        return this;
    }
}
/*
        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);
 */