package ph.com.guanzongroup.cas.invx;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetMetaDataImpl;
import javax.sql.rowset.RowSetProvider;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class InvSupplierPriceTest {

    private GRiderCAS gr;

    @Before
    public void setUp() throws Exception {
        gr = mock(GRiderCAS.class);
        when(gr.getServerDate()).thenReturn(Timestamp.valueOf("2026-11-30 08:00:00"));
    }

    @Test
    public void addDetailNeedsTheSourceNo() throws Exception {
        InvSupplierPrice loPrice = new InvSupplierPrice(gr, "M001", "SUP01", "U001");
        try {
            loPrice.addDetail("01", "STK01", 1, 10);
            fail("expected an error");
        } catch (GuanzonException ex) {
            assertTrue(ex.getMessage().contains("Invalid Source No"));
        }
        verify(gr, never()).executeQuery(anyString());
    }

    @Test
    public void addDetailNeedsTheStockInTheBranch() throws Exception {
        when(gr.executeQuery(anyString())).thenReturn(rows(
                new String[]{"sWHouseID", "sStockIDx", "sBranchCD", "sStockIDy"},
                new Object[]{null, null, null, "STK01"}));
        InvSupplierPrice loPrice = new InvSupplierPrice(gr, "M001", "SUP01", "U001");
        loPrice.initTransaction("M00126000001");
        try {
            loPrice.addDetail("01", "STK01", 1, 10);
            fail("expected an error");
        } catch (GuanzonException ex) {
            assertTrue(ex.getMessage().contains("does not exist in the branch"));
        }
    }

    @Test
    public void firstPurchaseFromSupplierInsertsTheSupplierPrice() throws Exception {
        when(gr.executeQuery(anyString())).thenAnswer(i -> {
            String lsSQL = i.getArgument(0);
            if (lsSQL.contains("Inv_Supplier c")) {
                return stock(100, 10, 100, null, 0);
            }
            return found();
        });
        InvSupplierPrice loPrice = new InvSupplierPrice(gr, "M001", "SUP01", "U001");
        loPrice.initTransaction("M00126000001");
        loPrice.addDetail("01", "STK01", 4, 120);
        loPrice.addDetail("01", "STK01", 6, 120); //same stock: quantities add up
        loPrice.saveTransaction();

        List<String> laSQL = writes();
        assertEquals(3, laSQL.size());
        assertTrue(laSQL.get(0).startsWith("UPDATE Inventory SET nUnitPrce = 120"));
        //(100 x 10 + 120 x 10) / 20
        assertTrue(laSQL.get(1), laSQL.get(1).contains("nAvgCostx = 110"));
        assertTrue(laSQL.get(2).startsWith("INSERT INTO Inv_Supplier"));
        assertTrue(laSQL.get(2).contains("sSupplier = 'SUP01'"));
        assertTrue(laSQL.get(2).contains("nAvePurcx = 120"));
        assertTrue(laSQL.get(2).contains("sSourceNo = 'M00126000001'"));
    }

    @Test
    public void laterPurchaseAveragesTheSupplierPrice() throws Exception {
        when(gr.executeQuery(anyString())).thenAnswer(i -> {
            String lsSQL = i.getArgument(0);
            if (lsSQL.contains("Inv_Supplier c")) {
                return stock(120, 0, 0, "STK01", 100);
            }
            return found();
        });
        InvSupplierPrice loPrice = new InvSupplierPrice(gr, "M001", "SUP01", "U001");
        loPrice.initTransaction("M00126000002");
        loPrice.addDetail("01", "STK01", 2, 120);
        loPrice.saveTransaction();

        List<String> laSQL = writes();
        //same unit price: Inventory is not updated; no average cost yet: it becomes the price
        assertEquals(2, laSQL.size());
        assertTrue(laSQL.get(0), laSQL.get(0).contains("nAvgCostx = 120"));
        assertTrue(laSQL.get(1).startsWith("UPDATE Inv_Supplier"));
        //(120 + 100) / 2
        assertTrue(laSQL.get(1), laSQL.get(1).contains("nAvePurcx = 110"));
    }

    private List<String> writes() throws Exception {
        ArgumentCaptor<String> loSQL = ArgumentCaptor.forClass(String.class);
        verify(gr, org.mockito.Mockito.atLeast(0)).executeQuery(loSQL.capture(), anyString(), eq("M001"), eq(""), anyString());
        return new ArrayList<>(loSQL.getAllValues());
    }

    private static ResultSet found() throws Exception {
        return rows(new String[]{"sWHouseID", "sStockIDx", "sBranchCD", "sStockIDy"},
                new Object[]{"W1", "STK01", "M001", "STK01"});
    }

    private static ResultSet stock(double fnUnitPrice, double fnOnHand, double fnAvgCost, String fsSupplierStock, double fnAvePurc) throws Exception {
        return rows(new String[]{"sStockIDx", "sBranchCD", "nAvgCostx", "nQtyOnHnd", "sStockIDy", "nUnitPrce",
            "sStockIDz", "zUnitPrce", "zAvePurcx", "sSourceNo"},
                new Object[]{"STK01", "M001", fnAvgCost, fnOnHand, "STK01", fnUnitPrice,
                    fsSupplierStock, fnAvePurc, fnAvePurc, ""});
    }

    private static ResultSet rows(String[] faColumns, Object[] faValues) throws Exception {
        CachedRowSet loRows = RowSetProvider.newFactory().createCachedRowSet();
        RowSetMetaDataImpl loMeta = new RowSetMetaDataImpl();
        loMeta.setColumnCount(faColumns.length);
        for (int i = 0; i < faColumns.length; i++) {
            loMeta.setColumnName(i + 1, faColumns[i]);
            loMeta.setColumnLabel(i + 1, faColumns[i]);
            loMeta.setColumnType(i + 1, faColumns[i].charAt(0) == 'n' || faColumns[i].startsWith("zA") || faColumns[i].startsWith("zU")
                    ? Types.DOUBLE : Types.VARCHAR);
        }
        loRows.setMetaData(loMeta);
        loRows.moveToInsertRow();
        for (int i = 0; i < faValues.length; i++) {
            loRows.updateObject(i + 1, faValues[i]);
        }
        loRows.insertRow();
        loRows.moveToCurrentRow();
        loRows.beforeFirst();
        return loRows;
    }
}
