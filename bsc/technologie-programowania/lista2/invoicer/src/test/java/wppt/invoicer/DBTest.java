package wppt.invoicer;

import static org.junit.Assert.*;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class DBTest {
    @Test
    public void importTest(){
        final CustomerManager manager = new MyManager();
        final DbManager dbManager = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            manager.addItem(new Item(1,"one", 12.5f, 4, "kg"));
            manager.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
            return null;
        }).when(dbManager).importDataBase(manager);
        dbManager.importDataBase(manager);
        assertEquals("123", manager.getCustomers()[0].getNip());
        assertEquals("one", manager.getInvoices()[0].getItems()[0].getName());
    }
    @Test
    public void exportTest(){
        CustomerManager manager = new MyManager();
        manager.addItem(new Item(1,"one", 12.5f, 4, "kg"));
        manager.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
        DbManager dbManager = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            assertEquals("123", manager.getCustomers()[0].getNip());
            assertEquals("one", manager.getInvoices()[0].getItems()[0].getName());
            return null;
        }).when(dbManager).importDataBase(manager);
        dbManager.exportDataBase(manager);
    }
}
