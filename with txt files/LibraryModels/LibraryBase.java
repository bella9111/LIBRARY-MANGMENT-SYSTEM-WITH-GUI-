package LibraryModels;


import java.util.ArrayList;

public abstract class LibraryBase {

    protected ArrayList<Book> books;

    public LibraryBase() {
        books = new ArrayList<>();
    }

    public abstract void addBook(Book book);

    public abstract boolean removeBook(String id);

    public abstract ArrayList<Book> search(String keyword);

    public abstract boolean checkoutBook(String id);

    public abstract boolean returnBook(String id);

    public abstract ArrayList<Book> listBooks();
}