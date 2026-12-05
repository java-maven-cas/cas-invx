package ph.com.guanzongroup.cas.invx.ui;

import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
import org.junit.Test;

import static org.junit.Assert.*;

public class InventoryScreensTest {

    @Test
    public void providerIsRegistered() {
        boolean found = false;
        for (ScreenProvider provider : ServiceLoader.load(ScreenProvider.class)) {
            found |= provider instanceof InventoryScreens;
        }
        assertTrue(found);
    }

    @Test
    public void everyScreenHasItsFxml() {
        InventoryScreens screens = new InventoryScreens();
        assertEquals("cas-invx", screens.getModule());
        assertEquals(2, screens.getScreens().size());
        for (ScreenEntry entry : screens.getScreens()) {
            assertNotNull(entry.getFxml(), InventoryScreens.class.getResource(entry.getFxml()));
            assertTrue(entry.getKeys().toString(), entry.getKeys().stream().anyMatch(k -> k.startsWith("ph.com.guanzongroup.integsys.views.")));
        }
    }

    @Test
    public void stylesArePackaged() {
        assertNotNull(InventoryScreens.class.getResource("/ph/com/guanzongroup/cas/invx/css/StyleSheet.css"));
        assertNotNull(InventoryScreens.class.getResource("/ph/com/guanzongroup/cas/invx/css/Tables.css"));
    }

    @Test
    public void actionsMatchWhatTheScreensHide() throws Exception {
        //the keys declared for user access are the ones each screen passes to ScreenAccess
        java.io.File loDir = new java.io.File(System.getProperty("invx.src", "src/main/java"), "ph/com/guanzongroup/cas/invx/ui");
        org.junit.Assume.assumeTrue("sources not found from " + new java.io.File(".").getAbsolutePath(), loDir.isDirectory());
        for (ScreenEntry entry : new InventoryScreens().getScreens()) {
            String lsSource = new String(java.nio.file.Files.readAllBytes(
                    new java.io.File(loDir, entry.getControllerClass().getSimpleName() + ".java").toPath()), "UTF-8");
            java.util.Set<String> laDeclared = new java.util.TreeSet<>();
            for (ph.com.guanzongroup.appdriver.agent.screen.ScreenAction action : entry.getActions()) {
                laDeclared.add(action.getKey());
            }
            java.util.Set<String> laUsed = new java.util.TreeSet<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\.action\\(\"([A-Z]+)\"").matcher(lsSource);
            while (m.find()) {
                laUsed.add(m.group(1));
            }
            assertEquals(entry.getControllerClass().getSimpleName(), laDeclared, laUsed);
        }
    }

    @Test
    public void popUpsArePackaged() {
        for (String lsFxml : new String[]{"InventoryLedger", "InventorySerial", "InventorySupplier"}) {
            assertNotNull(lsFxml, InventoryScreens.class.getResource("/ph/com/guanzongroup/cas/invx/ui/" + lsFxml + ".fxml"));
        }
    }
}
