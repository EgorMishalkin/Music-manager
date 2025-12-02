import org.junit.Test;
import org.junit.Assert;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class XMLManagerTest {

    @Test
    public void testSaveAndLoadGroups() throws Exception {
        List<String> groups = new ArrayList<>();
        groups.add("Beatles (1960)");
        groups.add("Queen (1970)");

        File tempFile = File.createTempFile("test_groups", ".xml");
        tempFile.deleteOnExit();

        XMLManager.saveGroupsToXML(groups, tempFile);

        List<String> loadedGroups = new ArrayList<>();
        XMLManager.loadGroupsFromXML(tempFile, loadedGroups);

        Assert.assertEquals(groups, loadedGroups);
    }
}
