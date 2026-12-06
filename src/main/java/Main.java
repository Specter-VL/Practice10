import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    // 1. Фильтрация книг с 2015 года,
    public static List<String> filterBooks(List<Book> books) {
        return books.stream()
                .filter(book -> book.getYear() >= 2015)
                .map(Book::getTitle)
                .sorted()
                .collect(Collectors.toList());
    }

    // 2. Средний год издания
    public static double getAverageYear(List<Book> books) {
        return books.stream()
                .mapToInt(Book::getYear)
                .average()
                .orElse(0);
    }

    // Сумма годов издания
    public static int getSumYears(List<Book> books) {
        return books.stream()
                .mapToInt(Book::getYear)
                .sum();
    }

    // Количество книг
    public static long countBooks(List<Book> books) {
        return books.size();
    }

    // 3. Проверка наличия хотя бы одной книги с 2015 года
    public static boolean hasRecentBooks(List<Book> books) {
        return books.stream()
                .anyMatch(book -> book.getYear() >= 2015);
    }

    // Проверка корректности годов всех книг
    public static boolean allYearsValid(List<Book> books) {
        return books.stream()
                .allMatch(book -> book.getYear() > 0);
    }

    // 4. Группировка книг по автору
    public static Map<String, List<Book>> groupByAuthor(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(Book::getAuthor));
    }

    // 5. Поиск лучшей книги по критерию варианта
    public static Optional<Book> findBest(List<Book> books) {
        return books.stream()
                .min(Comparator.comparingInt(Book::getYear));
    }

    // 6. Отдельный метод поиска самой старой книги
    public static Book findOldestBook(List<Book> books) {
        return books.stream()
                .min(Comparator.comparingInt(Book::getYear))
                .orElse(null);
    }

    // 7. Вычисление периода между двумя датами
    public static Period getPeriodBetween(
            LocalDate firstDate,
            LocalDate secondDate) {

        return Period.between(firstDate, secondDate);
    }

    // 8. Чтение книг из файла с помощью Files.lines и Stream
    // Формат строки: название;автор;год
    public static List<Book> readBooksFromFile(Path path)
            throws IOException {

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(line -> line.split(";"))
                    .filter(parts -> parts.length == 3)
                    .map(parts -> new Book(
                            parts[0].trim(),
                            parts[1].trim(),
                            Integer.parseInt(parts[2].trim())
                    ))
                    .collect(Collectors.toList());
        }
    }

    // Основной запуск программы
    public static void main(String[] args) {

        List<Book> books = new ArrayList<>();

        books.add(new Book("Властелин колец", "Джон Толкин", 1954));
        books.add(new Book("Гарри Поттер", "Джоан Роулинг", 1997));
        books.add(new Book("Цветы для Элджернона", "Дэниел Киз", 1966));
        books.add(new Book("Тонкое искусство пофигизма", "Марк Мэнсон", 2016));
        books.add(new Book("Homo Deus", "Юваль Ной Харари", 2015));
        books.add(new Book("Атомные привычки", "Джеймс Клир", 2018));
        books.add(new Book("Думай медленно решай быстро", "Даниэль Канеман", 2011));
        books.add(new Book("Богатый папа, бедный папа", "Роберт Кийосаки", 1997));
        books.add(new Book("1984", "Джордж Оруэлл", 1949));
        books.add(new Book("Мастер и Маргарита", "Михаил Булгаков", 1967));
        books.add(new Book("Маленький принц", "Антуан де Сент-Экзюпери", 1943));
        books.add(new Book("Шантарам", "Грегори Дэвид Робертс", 2003));

        // Фильтрация, map и сортировка
        System.out.println("=== Книги, изданные с 2015 года ===");
        System.out.println(filterBooks(books));

        // Агрегатные операции
        System.out.println("\n=== Агрегатные операции ===");
        System.out.println("Средний год издания: " + getAverageYear(books));
        System.out.println("Сумма годов издания: " + getSumYears(books));
        System.out.println("Количество книг: " + countBooks(books));

        // anyMatch и allMatch
        System.out.println("\n=== Проверки anyMatch и allMatch ===");
        System.out.println("Есть книги с 2015 года: " +
                hasRecentBooks(books));
        System.out.println("Все годы корректны: " +
                allYearsValid(books));

        // Группировка по автору
        System.out.println("\n=== Группировка по авторам ===");
        groupByAuthor(books).forEach((author, authorBooks) ->
                System.out.println(author + ": " + authorBooks));

        // Поиск через findBest
        System.out.println("\n=== Поиск через findBest ===");

        Optional<Book> bestBook = findBest(books);

        System.out.println("Через Optional.map: " +
                bestBook.map(Book::getTitle)
                        .orElse("Книга не найдена"));

        System.out.println("Через orElse: " +
                bestBook.orElse(
                        new Book("Нет книги", "Нет автора", 0)
                ));

        try {
            Book result = bestBook.orElseThrow(
                    () -> new NoSuchElementException("Список книг пуст")
            );

            System.out.println("Через orElseThrow: " + result);

        } catch (NoSuchElementException exception) {
            System.out.println("Тип исключения: " +
                    exception.getClass().getSimpleName());
            System.out.println("Сообщение: " + exception.getMessage());
        }

        // Проверка findBest на пустом списке
        System.out.println("\n=== Проверка Optional с пустым списком ===");

        List<Book> emptyBooks = new ArrayList<>();
        Optional<Book> emptyResult = findBest(emptyBooks);

        System.out.println("Optional пустой: " + emptyResult.isEmpty());

        System.out.println("Результат через map и orElse: " +
                emptyResult.map(Book::getTitle)
                        .orElse("Книга не найдена"));

        try {
            emptyResult.orElseThrow(
                    () -> new NoSuchElementException("Список книг пуст")
            );

        } catch (NoSuchElementException exception) {
            System.out.println("Тип исключения: " +
                    exception.getClass().getSimpleName());
            System.out.println("Сообщение: " + exception.getMessage());
        }

        // Отдельный поиск самой старой книги
        System.out.println("\n=== Самая старая книга ===");

        Book oldestBook = findOldestBook(books);

        if (oldestBook != null) {
            System.out.println("Самая старая книга: " + oldestBook);
        } else {
            System.out.println("Книги не найдены");
        }

        // Period
        System.out.println("\n=== Period между датами ===");

        LocalDate firstDate = LocalDate.of(2015, 1, 1);
        LocalDate secondDate = LocalDate.of(2020, 6, 15);

        Period period = getPeriodBetween(firstDate, secondDate);

        System.out.println("Период: " +
                period.getYears() + " лет, " +
                period.getMonths() + " месяцев, " +
                period.getDays() + " дней");

        // Чтение файла
        System.out.println("\n=== Чтение книг из файла ===");

        try {
            List<Book> fileBooks =
                    readBooksFromFile(Path.of("books.txt"));

            fileBooks.forEach(System.out::println);

        } catch (IOException exception) {
            System.out.println(
                    "Ошибка чтения файла: " + exception.getMessage()
            );
        }
    }
}