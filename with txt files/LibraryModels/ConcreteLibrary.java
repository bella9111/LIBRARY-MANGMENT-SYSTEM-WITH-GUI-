package LibraryModels;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ConcreteLibrary extends LibraryBase {

    protected final List<Admin> admins = new ArrayList<>();
    protected final List<Librarian> librarians = new ArrayList<>();
    protected final List<Patron> patrons = new ArrayList<>();
    private final Map<String, LinkedList<Patron>> reservationQueues = new HashMap<>();

    public ConcreteLibrary() {
        super();
        FileStorage.loadAll(this);
        if (admins.isEmpty()) {
            admins.add(new Admin("admin", "adminpass", this));
            FileStorage.saveAll(this);
        }
    }

    public void addPatron(Patron p) {
        patrons.add(p);
        FileStorage.saveAll(this);
    }

    public void addLibrarian(Librarian l) {
        librarians.add(l);
        FileStorage.saveAll(this);
    }

    public Patron findPatronByUsername(String u) {
        for (Patron p : patrons) if (p.getUsername().equals(u)) return p;
        return null;
    }

    public java.util.List<Patron> getPatrons() {
        return new ArrayList<>(patrons);
    }

    public java.util.List<Librarian> getLibrarians() {
        return new ArrayList<>(librarians);
    }

    public java.util.List<Admin> getAdmins() {
        return new ArrayList<>(admins);
    }

    public boolean userExists(String username) {
        if (username == null) return false;
        for (Admin a : admins) if (username.equals(a.getUsername())) return true;
        for (Librarian l : librarians) if (username.equals(l.getUsername())) return true;
        for (Patron p : patrons) if (username.equals(p.getUsername())) return true;
        return false;
    }


    public void deleteUser(String username) {
        for (Patron p : patrons) {
            if (p.getUsername().equals(username)) {
                patrons.remove(p);
                break;
            }
        }
        for (Librarian l : librarians) {
            if (l.getUsername().equals(username)) {
                librarians.remove(l);
                break;
            }
        }
        for (Admin a : admins) {
            if (a.getUsername().equals(username)) {
                admins.remove(a);
                break;
            }
        }

        FileStorage.saveAll(this);
    }


    public User authenticateUser(String username, String password) {
        for (Admin a : admins) if (a.getUsername().equals(username) && a.getPassword().equals(password)) return a;
        for (Librarian l : librarians)
            if (l.getUsername().equals(username) && l.getPassword().equals(password)) return l;
        for (Patron p : patrons) if (p.getUsername().equals(username) && p.getPassword().equals(password)) return p;
        return null;
    }

    public void placeReservation(String bookId, Patron patron) {
        Book book = findBookById(bookId);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        if (book.getAvailability() == Availability.AVAILABLE) {
            System.out.println("Book is available. Please check out.");
            return;
        }
        reservationQueues.computeIfAbsent(bookId, k -> new LinkedList<>()).add(patron);
        if (book.getAvailability() != Availability.RESERVED) book.setAvailability(Availability.RESERVED);
        FileStorage.saveAll(this);
        System.out.println("Reservation successfully placed for: " + book.getTitle());
    }

    public Patron handleReturnAndNotify(String bookId) {
        Book book = findBookById(bookId);
        if (book == null) return null;
        LinkedList<Patron> queue = reservationQueues.get(bookId);
        if (queue != null && !queue.isEmpty()) {
            Patron next = queue.poll();
            book.setAvailability(Availability.RESERVED);
            if (queue.isEmpty()) reservationQueues.remove(bookId);
            FileStorage.saveAll(this);
            return next;
        } else {
            book.setAvailability(Availability.AVAILABLE);
            FileStorage.saveAll(this);
            return null;
        }
    }

    public Book findBookById(String id) {
        for (Book b : books) if (b.getId().equals(id)) return b;
        return null;
    }

    @Override
    public void addBook(Book book) {
        books.add(book);
        FileStorage.saveAll(this);
    }

    @Override
    public boolean removeBook(String id) {
        boolean removed = false;
        for (Book b : books) {
            if (b.getId().equals(id)) {
                removed = books.remove(b);
                break;
            }
        }
        if (removed) FileStorage.saveAll(this);
        return removed;
    }

    @Override
    public ArrayList<Book> search(String keyword) {
        ArrayList<Book> results = new ArrayList<>();
        keyword = (keyword == null ? "" : keyword).toLowerCase();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword) || b.getAuthor().toLowerCase().contains(keyword) || b.getGenre().toLowerCase().contains(keyword))
                results.add(b);
        }
        return results;
    }

    @Override
    public boolean checkoutBook(String id) {
        Book book = findBookById(id);
        if (book != null && book.getAvailability() == Availability.AVAILABLE) {
            book.setAvailability(Availability.CHECKED_OUT);
            FileStorage.saveAll(this);
            return true;
        }
        return false;
    }

    @Override
    public boolean returnBook(String id) {
        Book book = findBookById(id);
        if (book != null && book.getAvailability() == Availability.CHECKED_OUT) {
            book.setAvailability(Availability.AVAILABLE);
            FileStorage.saveAll(this);
            return true;
        }
        return false;
    }

    @Override
    public ArrayList<Book> listBooks() {
        return books;
    }
}
