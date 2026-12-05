package ph.com.guanzongroup.cas.invx.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.lang.reflect.Field;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import org.junit.BeforeClass;
import org.junit.Test;
import ph.com.guanzongroup.cas.invx.Metadata;
import ph.com.guanzongroup.cas.invx.services.InvModels;

public class ChildUnitLazyTest {

    private static GRiderCAS driver;

    @BeforeClass
    public static void metadata() throws Exception {
        File loDir = Metadata.folder();
        Metadata.write(loDir, "Model_Inventory", Metadata.INVENTORY);
        Metadata.write(loDir, "Model_Inventory_Child_Unit", Metadata.CHILD_UNIT);
        driver = mock(GRiderCAS.class);
        when(driver.getServerDate()).thenReturn(new java.sql.Timestamp(System.currentTimeMillis()));
    }

    @Test
    public void openingTheChildUnitDoesNotBuildTheInventory() throws Exception {
        Model_Inventory_Child_Unit loModel = new InvModels(driver).Inventory_Child_Unit();
        Field loField = Model_Inventory_Child_Unit.class.getDeclaredField("poInventory");
        loField.setAccessible(true);
        assertNull(loField.get(loModel));
    }

    @Test
    public void inventoryIsBuiltOnFirstUseAndKept() throws Exception {
        Model_Inventory_Child_Unit loModel = new InvModels(driver).Inventory_Child_Unit();
        loModel.setStockId("");
        Model_Inventory loInventory = loModel.Inventory();
        assertNotNull(loInventory);
        assertEquals(EditMode.UNKNOWN, loInventory.getEditMode());
        assertSame(loInventory, loModel.Inventory());
        //no stock ID: nothing is read
        verify(driver, never()).executeQuery(anyString());
    }
}
