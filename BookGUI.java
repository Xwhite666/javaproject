import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class BookGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private Catalogue catalogue;

    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JTextField genreField;
    private JTextField yearField;
    private JTextField searchField;

    private DefaultListModel<String> listModel;
    private JList<String> bookList;

    public BookGUI() {
        catalogue = new Catalogue();

        setTitle("Каталог книг");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
        refreshList(catalogue.getAllPublications());
    }

    private void createInterface() {
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        titleField = new JTextField();
        authorField = new JTextField();
        publisherField = new JTextField();
        genreField = new JTextField();
        yearField = new JTextField();
        searchField = new JTextField();

        inputPanel.add(new JLabel("Назва:"));
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Автор:"));
        inputPanel.add(authorField);

        inputPanel.add(new JLabel("Видавництво:"));
        inputPanel.add(publisherField);

        inputPanel.add(new JLabel("Жанр:"));
        inputPanel.add(genreField);

        inputPanel.add(new JLabel("Рік:"));
        inputPanel.add(yearField);

        inputPanel.add(new JLabel("Пошук за назвою:"));
        inputPanel.add(searchField);

        JButton addButton = new JButton("Додати книгу");
        JButton removeButton = new JButton("Видалити книгу");
        JButton updateButton = new JButton("Оновити книгу");
        JButton saveButton = new JButton("Зберегти у файл");
        JButton loadButton = new JButton("Завантажити з файлу");
        JButton searchButton = new JButton("Пошук");
        JButton resetButton = new JButton("Скинути параметри пошуку");

        JPanel buttonPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(resetButton);

        listModel = new DefaultListModel<String>();
        bookList = new JList<String>(listModel);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(bookList), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addBook());
        removeButton.addActionListener(e -> removeBook());
        updateButton.addActionListener(e -> updateBook());
        saveButton.addActionListener(e -> saveCatalogue());
        loadButton.addActionListener(e -> loadCatalogue());
        searchButton.addActionListener(e -> searchBook());
        resetButton.addActionListener(e -> resetSearch());
    }

    private void addBook() {
        try {
            Book book = createBookFromFields();
            catalogue.addPublication(book);
            refreshList(catalogue.getAllPublications());
            clearFields();
            showMessage("Книгу додано.");
        } catch (NumberFormatException e) {
            showMessage("Помилка: рік повинен бути цілим числом.");
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage());
        }
    }

    private void removeBook() {
        try {
            String title = titleField.getText().trim();
            checkText(title, "Введіть назву книги для видалення.");
            catalogue.removePublicationByTitle(title);
            refreshList(catalogue.getAllPublications());
            clearFields();
            showMessage("Книгу видалено.");
        } catch (BookNotFoundException e) {
            showMessage(e.getMessage());
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage());
        }
    }

    private void updateBook() {
        try {
            String title = titleField.getText().trim();
            checkText(title, "Введіть назву книги для оновлення.");

            catalogue.removePublicationByTitle(title);
            Book updatedBook = createBookFromFields();
            catalogue.addPublication(updatedBook);

            refreshList(catalogue.getAllPublications());
            clearFields();
            showMessage("Книгу оновлено.");
        } catch (BookNotFoundException e) {
            showMessage(e.getMessage());
        } catch (NumberFormatException e) {
            showMessage("Помилка: рік повинен бути цілим числом.");
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage());
        }
    }

    private void saveCatalogue() {
        try {
            catalogue.saveToFile("catalogue.dat");
            showMessage("Каталог збережено у файл catalogue.dat.");
        } catch (IOException e) {
            showMessage("Помилка збереження файлу.");
        }
    }

    private void loadCatalogue() {
        try {
            catalogue.loadFromFile("catalogue.dat");
            refreshList(catalogue.getAllPublications());
            showMessage("Каталог завантажено з файлу catalogue.dat.");
        } catch (IOException e) {
            showMessage("Помилка читання файлу.");
        } catch (ClassNotFoundException e) {
            showMessage("Помилка класу під час завантаження.");
        }
    }

    private void searchBook() {
        String title = searchField.getText().trim();

        if (title.length() == 0) {
            showMessage("Введіть назву або частину назви для пошуку.");
            return;
        }

        ArrayList<Publication> result = catalogue.findPublicationsByPartialTitle(title);
        refreshList(result);
    }

    private void resetSearch() {
        searchField.setText("");
        refreshList(catalogue.getAllPublications());
    }

    private Book createBookFromFields() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String publisher = publisherField.getText().trim();
        String genre = genreField.getText().trim();
        String yearText = yearField.getText().trim();

        checkText(title, "Назва не може бути порожньою.");
        checkText(author, "Автор не може бути порожнім.");
        checkText(publisher, "Видавництво не може бути порожнім.");
        checkText(genre, "Жанр не може бути порожнім.");
        checkText(yearText, "Рік не може бути порожнім.");

        int year = Integer.parseInt(yearText);

        if (year <= 0) {
            throw new IllegalArgumentException("Рік повинен бути більшим за 0.");
        }

        return new Book(title, year, author, publisher, genre);
    }

    private void refreshList(ArrayList<Publication> publications) {
        listModel.clear();

        for (Publication publication : publications) {
            listModel.addElement(publication.toString());
        }
    }

    private void clearFields() {
        titleField.setText("");
        authorField.setText("");
        publisherField.setText("");
        genreField.setText("");
        yearField.setText("");
    }

    private void checkText(String text, String message) {
        if (text.length() == 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        BookGUI gui = new BookGUI();
        gui.setVisible(true);
    }
}
