public class BookNotFoundException extends Exception {

    public BookNotFoundException(String title) {
        super("Публікацію з назвою '" + title + "' не знайдено.");
    }
}
