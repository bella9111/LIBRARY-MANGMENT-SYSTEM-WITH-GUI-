package LibraryModels;

import java.time.LocalDate;
import java.util.*;

public class Patron extends User {
    private String name;
    private String email;
    private String phone;

    private Map<Book, LocalDate> checkedOutBooks = new HashMap<>();
    private List<Book> history = new ArrayList<>();
    private List<String> notifications = new ArrayList<>(); 

    public Patron(String username, String password, String name, String email, String phone) {
        super(username, password);
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public void addNotification(String msg) {
        notifications.add(msg);
    }

    public List<String> getNotifications() {
        return new ArrayList<>(notifications);
    }

    public void clearNotifications() {
        notifications.clear();
    }

    public void recordCheckout(Book book) {
        checkedOutBooks.put(book, LocalDate.now().plusDays(14));
        history.add(book);
    }

    public void recordReturn(Book book) {
        checkedOutBooks.remove(book);
    }

    public void renewBook(Book book) {
        if (!checkedOutBooks.containsKey(book)) {
            System.out.println("You have not checked out this book.");
            return;
        }
        checkedOutBooks.put(book, checkedOutBooks.get(book).plusDays(14));
        System.out.println("Renewed: " + book.getTitle());
    }

    public void reserveBook(String bookId, ConcreteLibrary library) {
        library.placeReservation(bookId, this);
        System.out.println("Reservation request placed for Book ID: " + bookId);
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Map<Book, LocalDate> getCheckedOutBooks() { return checkedOutBooks; }
    public List<Book> getHistory() { return history; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
}
