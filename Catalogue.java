import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class Catalogue {

    private ArrayList<Publication> publications;

    public Catalogue() {
        publications = new ArrayList<Publication>();
    }

    public void addPublication(Publication publication) {
        publications.add(publication);
    }

    public void removePublicationByTitle(String title) throws BookNotFoundException {
        Publication publication = findPublicationByTitle(title);
        publications.remove(publication);
    }

    public Publication findPublicationByTitle(String title) throws BookNotFoundException {
        for (Publication publication : publications) {
            if (publication.getTitle().equalsIgnoreCase(title)) {
                return publication;
            }
        }

        throw new BookNotFoundException(title);
    }

    public ArrayList<Publication> findPublicationsByPartialTitle(String title) {
        ArrayList<Publication> result = new ArrayList<Publication>();

        for (Publication publication : publications) {
            if (publication.getTitle().toLowerCase().contains(title.toLowerCase())) {
                result.add(publication);
            }
        }

        return result;
    }

    public ArrayList<Publication> getAllPublications() {
        return publications;
    }

    public void saveToFile(String filename) throws IOException {
        ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(filename));
        outputStream.writeObject(publications);
        outputStream.close();
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) throws IOException, ClassNotFoundException {
        ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(filename));
        publications = (ArrayList<Publication>) inputStream.readObject();
        inputStream.close();
    }
}
