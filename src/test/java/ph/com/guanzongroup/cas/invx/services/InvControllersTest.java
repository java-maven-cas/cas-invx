package ph.com.guanzongroup.cas.invx.services;

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ph.com.guanzongroup.appdriver.base.LogWrapper;
import org.junit.Test;

public class InvControllersTest {

    @Test
    public void withoutTheDriverControllersAreNullAndLogged() throws Exception {
        LogWrapper loLog = mock(LogWrapper.class);
        InvControllers loControllers = new InvControllers(null, loLog);
        assertNull(loControllers.Inventory());
        assertNull(loControllers.InventoryMaster());
        assertNull(loControllers.InventorySerial());
        assertNull(loControllers.InventoryChildUnit());
        verify(loLog).severe(contains("InvControllers.Inventory:"));
        verify(loLog).severe(contains("InvControllers.InventoryChildUnit:"));
    }

    @Test
    public void withoutTheDriverOrLogNothingFails() throws Exception {
        assertNull(new InvControllers(null, null).Inventory());
    }
}
