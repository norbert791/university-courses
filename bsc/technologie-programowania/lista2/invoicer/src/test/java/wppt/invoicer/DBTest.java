package wppt.invoicer;

import static org.junit.Assert.*;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.xml.crypto.Data;
import java.util.Objects;

import static org.mockito.Mockito.*;

public class DBTest {
    @Test
    public void importTest(){
        CustomerManager cb = new MyManager();
        DbManager db = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            cb.addItem(new Item(1,"one", 12.5f, 4, "kg"));
            cb.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
            return null;
        }).when(db).importDataBase(cb);
        db.importDataBase(cb);
        assertEquals("123", cb.getCustomers()[0].getNip());
        assertEquals("one", cb.getInvoices()[0].getItems()[0].getName());
    }
    @Test
    public void exportTest(){
        CustomerManager cb = new MyManager();
        cb.addItem(new Item(1,"one", 12.5f, 4, "kg"));
        cb.createInvoice(new Customer("123", "imie", "nazwisko", "adres"),"12-12-12r.");
        DbManager db = Mockito.mock(DbManager.class);
        doAnswer(invocation -> {
            assertEquals("123", cb.getCustomers()[0].getNip());
            assertEquals("one", cb.getInvoices()[0].getItems()[0].getName());
            return null;
        }).when(db).importDataBase(cb);
        db.exportDataBase(cb);
    }
}
