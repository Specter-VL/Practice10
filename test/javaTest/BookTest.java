import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class BookTest {

    // Создание тестовых данных
    private List<Book> createBooks() {
        return Arrays.asList(
                new Book("Атомные привычки", "Джеймс Клир", 2018),
                new Book("Homo Deus", "Юваль Ной Харари", 2015),
                new Book("1984", "Джордж Оруэлл", 1949),
                new Book("Маленький принц",
                        "Антуан де Сент-Экзюпери", 1943)
        );
    }

    // 1. Проверка фильтрации и сортировки
    @Test
    void testFilterBooks() {
        List<String> result = Main.filterBooks(createBooks());

        assertEquals(2, result.size());

        assertEquals(
                Arrays.asList("Homo Deus", "Атомные привычки"),
                result
        );
    }

    // 2. Проверка агрегатных операций
    @Test
    void testAggregateOperations() {
        List<Book> books = createBooks();

        assertEquals(1981.25, Main.getAverageYear(books));
        assertEquals(7925, Main.getSumYears(books));
        assertEquals(4, Main.countBooks(books));
    }

    // 3. Проверка anyMatch и allMatch
    @Test
    void testMatchOperations() {
        List<Book> books = createBooks();

        assertTrue(Main.hasRecentBooks(books));
        assertTrue(Main.allYearsValid(books));

        List<Book> invalidBooks = List.of(
                new Book("Тест", "Автор", -1)
        );

        assertFalse(Main.allYearsValid(invalidBooks));
        assertFalse(Main.hasRecentBooks(invalidBooks));
    }

    // 4. Проверка группировки по автору
    @Test
    void testGroupByAuthor() {
        Map<String, List<Book>> result =
                Main.groupByAuthor(createBooks());

        assertEquals(4, result.size());
        assertTrue(result.containsKey("Джеймс Клир"));
        assertEquals(1, result.get("Джеймс Клир").size());
    }

    // 5. Проверка findBest
    @Test
    void testFindBest() {
        Optional<Book> result = Main.findBest(createBooks());

        assertTrue(result.isPresent());
        assertEquals("Маленький принц", result.get().getTitle());
        assertEquals(1943, result.get().getYear());

        // Проверка Optional.map()
        String title = result.map(Book::getTitle)
                .orElse("Нет книги");

        assertEquals("Маленький принц", title);

        // Проверка Optional.orElse()
        Book book = result.orElse(
                new Book("Нет книги", "Нет автора", 0)
        );

        assertEquals("Маленький принц", book.getTitle());

        // Проверка Optional.orElseThrow()
        assertDoesNotThrow(() ->
                result.orElseThrow(
                        () -> new NoSuchElementException("Список пуст")
                )
        );
    }

    // 6. Проверка findBest с пустым списком
    @Test
    void testFindBestEmptyList() {
        List<Book> books = new ArrayList<>();

        Optional<Book> result = Main.findBest(books);

        assertTrue(result.isEmpty());

        assertEquals("Книга не найдена",
                result.map(Book::getTitle)
                        .orElse("Книга не найдена"));

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> result.orElseThrow(
                        () -> new NoSuchElementException(
                                "Список книг пуст"
                        )
                )
        );

        assertEquals("Список книг пуст", exception.getMessage());
    }

    // 7. Проверка отдельного метода поиска самой старой книги
    @Test
    void testFindOldestBook() {
        Book result = Main.findOldestBook(createBooks());

        assertNotNull(result);
        assertEquals("Маленький принц", result.getTitle());
        assertEquals(1943, result.getYear());
    }

    // Проверка поиска самой старой книги в пустом списке
    @Test
    void testFindOldestBookEmptyList() {
        Book result = Main.findOldestBook(new ArrayList<>());

        assertNull(result);
    }

    // 8. Проверка Period
    @Test
    void testPeriodBetweenDates() {
        LocalDate firstDate = LocalDate.of(2015, 1, 1);
        LocalDate secondDate = LocalDate.of(2020, 6, 15);

        Period result =
                Main.getPeriodBetween(firstDate, secondDate);

        assertEquals(5, result.getYears());
        assertEquals(5, result.getMonths());
        assertEquals(14, result.getDays());
    }

    // 9. Проверка чтения книг из файла
    @Test
    void testReadBooksFromFile() throws Exception {
        Path path = Path.of("books.txt");

        assertTrue(Files.exists(path),
                "Файл books.txt не найден");

        List<Book> result = Main.readBooksFromFile(path);

        assertFalse(result.isEmpty());
        assertEquals(4, result.size());

        assertEquals("Властелин колец",
                result.get(0).getTitle());
    }
}