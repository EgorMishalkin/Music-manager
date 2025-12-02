import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.AfterClass;
import org.junit.Assert;

public class ValidatorTest {

    @BeforeClass
    public static void beforeAllTests() {
        System.out.println("Начало тестирования Validator");
    }

    @AfterClass
    public static void afterAllTests() {
        System.out.println("Конец тестирования Validator");
    }

    @Before
    public void beforeEachTest() {
        System.out.println("Запуск теста");
    }

    @After
    public void afterEachTest() {
        System.out.println("Завершение теста");
    }

    @Test
    public void testCheckNotEmpty() throws BlankFieldError {
        // Проверяем корректные данные
        Validator.checkNotEmpty("Test", "Поле");
    }

    @Test(expected = BlankFieldError.class)
    public void testCheckNotEmptyThrowsException() throws BlankFieldError {
        // Должно выбросить исключение для пустой строки
        Validator.checkNotEmpty("", "Поле");
    }

    @Test
    public void testCheckIsNumber() throws BlankFieldError {
        // Проверка корректного числа
        Validator.checkIsNumber("123", "Год");
    }

    @Test(expected = BlankFieldError.class)
    public void testCheckIsNumberThrowsException() throws BlankFieldError {
        // Некорректное число
        Validator.checkIsNumber("abc", "Год");
    }
}
