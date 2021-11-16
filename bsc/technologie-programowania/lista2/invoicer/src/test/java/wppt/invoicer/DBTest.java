package wppt.invoicer;

import static org.junit.Assert.*;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Objects;

import static org.mockito.Mockito.*;

public class DBTest {
    @Test
    public void importTest(){
        Terminal tested = new Terminal();
        DbManager db = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            tested.addItem(new Item(1,"one", 12.5f, 4, "kg"));
            tested.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
            return null;
        }).when(db).importDataBase();
        db.importDataBase();
        assertEquals("123", tested.getCustomers()[0].getNip());
        assertEquals("one", tested.getInvoices()[0].getItems()[0].getName());
    }
    @Test
    public void exportTest(){
        Terminal tested = new Terminal();
        tested.addItem(new Item(1,"one", 12.5f, 4, "kg"));
        tested.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
        DbManager db = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            assertEquals("123", tested.getCustomers()[0].getNip());
            assertEquals("one", tested.getInvoices()[0].getItems()[0].getName());
            return null;
        }).when(db).importDataBase();
        db.exportDataBase();
    }
}
