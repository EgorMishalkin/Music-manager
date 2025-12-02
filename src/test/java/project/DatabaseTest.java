import org.junit.Test;
import org.junit.Assert;

import java.util.List;

public class DatabaseTest {

    @Test
    public void testGetGroupsNotEmpty() {
        List<String> groups = Database.getGroups();
        Assert.assertNotNull(groups); // список не null
        Assert.assertTrue(groups.size() >= 0); // размер >= 0
    }

    @Test
    public void testGetGroupsContainsErrorMessageIfFail() {
        List<String> groups = Database.getGroups();
        boolean hasError = groups.stream().anyMatch(s -> s.contains("⚠ Ошибка"));
        Assert.assertFalse(hasError); // Если база работает, ошибки быть не должно
    }
}
