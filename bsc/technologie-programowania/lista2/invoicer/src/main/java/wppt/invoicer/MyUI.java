package wppt.invoicer;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;

public class MyUI {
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
            Panel customer = new Panel();
            customer.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            Label nip = new Label(invoice.getNip());
            Label name = new Label(invoice.getName());
            Label lastName = new Label(invoice.getLastName());
            Label address = new Label(invoice.getAddress());
            customer.addComponent(nip);
            customer.addComponent(name);
            customer.addComponent(lastName);
            customer.addComponent(address);
            Panel tagPanel = new Panel();
            tagPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            tagPanel.addComponent(new Label("Nip"));
            tagPanel.addComponent(new Label("Imie"));
            tagPanel.addComponent(new Label("Nazwisko"));
            tagPanel.addComponent(new Label("Adres"));
            Panel itemTags = new Panel();
            itemTags.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            itemTags.addComponent(new Label("L. porz"));
            itemTags.addComponent(new Label("Id"));
            itemTags.addComponent(new Label("Nazwa"));
            itemTags.addComponent(new Label("Cena za jedn."));
            itemTags.addComponent(new Label("Ilosc"));
            itemTags.addComponent(new Label("Rodzaj ilości"));
            itemTags.addComponent(new Label("Podatek"));
            itemTags.addComponent(new Label("Cena laczna netto"));
            this.addComponent(tagPanel);
            this.addComponent(customer);
            this.addComponent(itemTags);

            Item[] temp = invoice.getItems();

            for (int i = 0; i < temp.length; i++) {
                this.addComponent(new ItemPanel(temp[i], i + 1));
            }
        }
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

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(), new EmptySpace(TextColor.ANSI.BLUE));
        gui.addWindowAndWait(window);

    }
}