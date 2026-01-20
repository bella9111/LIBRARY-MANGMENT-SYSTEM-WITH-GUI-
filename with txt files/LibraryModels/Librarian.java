package LibraryModels;

import java.util.*;
import java.time.LocalDate;

public class Librarian extends User {

    private ConcreteLibrary library;
    private String email;
    private String phone;
    private String notificationPreference = "Email"; 

    public Librarian(String username, String password, ConcreteLibrary library) {
        super(username, password);
        this.library = library;
    }

    private Book findBook(String id) {
        return library.findBookById(id);
    }

    public void checkoutForPatron(String bookId, Patron patron) {
        Book book = findBook(bookId);
        if (book == null) { System.out.println("Book not found."); return; }

        if (book.getAvailability() == Availability.CHECKED_OUT) {
            System.out.println("Book is currently checked out."); return;
        }

        if (library.checkoutBook(bookId) || book.getAvailability() == Availability.RESERVED) {
            if (book.getAvailability() == Availability.RESERVED) book.setAvailability(Availability.CHECKED_OUT);
            patron.recordCheckout(book);
            System.out.println("Librarian checked out '" + book.getTitle() + "' for " + patron.getName());
        } else {
            System.out.println("Book is not available (Status: " + book.getAvailability() + ").");
        }
    }

    public void returnBook(String bookId, Patron patron) {
        Book book = findBook(bookId);
        if (book == null) { System.out.println("Book not found."); return; }

        patron.recordReturn(book);

        Patron nextPatron = library.handleReturnAndNotify(bookId);
        if (nextPatron != null) {
            notifyReservation(nextPatron, book); 
        }
    }

    public void reserveBook(String bookId, Patron patron) {
        library.placeReservation(bookId, patron);
    }

    private void notifyReservation(Patron patron, Book book) {
        String message = "Your reserved book '" + book.getTitle() + "' is now available for pickup!";
        patron.addNotification(message); 
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getNotificationPreference() { return notificationPreference; }
    public void setNotificationPreference(String pref) { this.notificationPreference = pref; }
}
