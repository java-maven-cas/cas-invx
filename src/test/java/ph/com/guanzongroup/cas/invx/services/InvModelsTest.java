package ph.com.guanzongroup.cas.invx.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import org.junit.BeforeClass;
import org.junit.Test;
import ph.com.guanzongroup.cas.invx.Metadata;
import ph.com.guanzongroup.cas.invx.model.Model_Inventory;
import ph.com.guanzongroup.cas.invx.model.Model_InventorySuperseded;
import ph.com.guanzongroup.cas.invx.model.Model_Inventory_Child_Unit;

public class InvModelsTest {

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
    public void withoutTheDriverEveryModelIsNull() {
        InvModels loModels = new InvModels(null);
        assertNull(loModels.Inventory());
        assertNull(loModels.InventorySuperseded());
        assertNull(loModels.InventoryMaster());
        assertNull(loModels.InventorySerial());
        assertNull(loModels.InventorySerialLedger());
        assertNull(loModels.InventorySerialRegistration());
        assertNull(loModels.ClassificationConfig());
        assertNull(loModels.InventorySupplier());
        assertNull(loModels.InventoryLedger());
        assertNull(loModels.Inventory_Child_Unit());
    }

    @Test
    public void eachCallGivesANewBlankModel() {
        InvModels loModels = new InvModels(driver);
        Model_Inventory loFirst = loModels.Inventory();
        Model_Inventory loSecond = loModels.Inventory();
        assertNotNull(loFirst);
        assertNotSame(loFirst, loSecond);
        assertEquals("Inventory", loFirst.getTable());
        assertEquals(EditMode.UNKNOWN, loFirst.getEditMode());
    }

    @Test
    public void supersededIsBuilt() {
        //cas-inv checked poInventory instead of poInventorySuperseded, so this could come back null
        Model_InventorySuperseded loModel = new InvModels(driver).InventorySuperseded();
        assertNotNull(loModel);
        assertEquals("Inventory", loModel.getTable());
    }

    @Test
    public void childUnitUsesItsTable() {
        Model_Inventory_Child_Unit loModel = new InvModels(driver).Inventory_Child_Unit();
        assertNotNull(loModel);
        assertEquals("Inventory_Child_Unit", loModel.getTable());
    }
}
