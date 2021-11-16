package wppt.invoicer;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.regex.Pattern;

public class MyUI implements UserInterface{
    /*public static void main(String[] args) throws IOException {

        // Setup terminal and screen layers
        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        // Create panel to hold components
        Panel panel = new Panel();
        panel.setLayoutManager(new GridLayout(2));

        panel.addComponent(new Label("Forename"));
        panel.addComponent(new TextBox());

        panel.addComponent(new Label("Surname"));
        panel.addComponent(new TextBox());

        panel.addComponent(new EmptySpace(new TerminalSize(0,0))); // Empty space underneath labels
        panel.addComponent(new Button("Submit"));

        // Create window to hold the panel
        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        // Create gui and start gui
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(), new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);

    }*/
    private class ItemPanel extends Panel {
        ItemPanel(Item item, int index) {
            this.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            Label orderingNumber = new Label(String.valueOf(index));
            Label id = new Label(String.valueOf(item.getId()));
            Label name = new Label(item.getName());
            Label unitPrice = new Label(String.valueOf(item.getUnitPrice()));
            Label quantity = new Label(String.valueOf(item.getQuantity()));
            Label quantitySpecifier = new Label(item.getQuantitySpecifier());
            Label tax = new Label(item.getTax());
            Label totalPrice = new Label(String.valueOf(item.getTotalPrice()));
            this.addComponent(orderingNumber);
            this.addComponent(id);
            this.addComponent(name);
            this.addComponent(unitPrice);
            this.addComponent(quantity);
            this.addComponent(quantitySpecifier);
            this.addComponent(tax);
            this.addComponent(totalPrice);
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
        wppt.invoicer.Terminal terminal;
        ItemPrompt(wppt.invoicer.Terminal terminal){
            this.terminal = terminal;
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
                    terminal.addItem(item);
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
        wppt.invoicer.Terminal terminal;
        CustomerPrompt(wppt.invoicer.Terminal terminal){
            this.terminal = terminal;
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
                    terminal.createInvoice(customer, date.getText());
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
    public void printInvoices(Invoice[] invoices) throws IOException {
        Panel panel = new Panel();
        panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        for (Invoice invoice : invoices) {
            panel.addComponent(new InvoicePanel(invoice));
        }
        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);

    }
    public void printCustomers(Customer[] customers) throws IOException{
        Panel panel = new Panel();
        Table<String> customer = new Table<String>("L. porz.", "NIP", "Imie", "Nazwisko", "Adres");
        for(int i = 0; i < customers.length; i++){
            customer.getTableModel().addRow(String.valueOf(i + 1), customers[i].getNip(), customers[i].getName(),
                    customers[i].getLastName(), customers[i].getAddress());
        }
        panel.setLayoutManager(new GridLayout(1));
        panel.addComponent(customer);

        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);
    }
    public void addItem(wppt.invoicer.Terminal UITerminal) throws IOException {
        ItemPrompt panel = new ItemPrompt(UITerminal);

        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);
    }
    public void createInvoice(wppt.invoicer.Terminal UIterminal) throws IOException{
        CustomerPrompt panel = new CustomerPrompt(UIterminal);

        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        BasicWindow window = new BasicWindow();
        window.setComponent(panel);

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);
    }
}