package LibraryModels;

import java.util.ArrayList;
import java.util.List;

public class Admin extends User {

    private ConcreteLibrary library;

    public Admin(String username, String password, ConcreteLibrary library) {
        super(username, password);
        this.library = library;
    }

    public void createUser(User user) {
        if (user == null) return;

        if (user instanceof Patron) {
            library.addPatron((Patron) user);
            System.out.println("Patron account created for: " + user.getUsername());
        } else if (user instanceof Librarian) {
            library.addLibrarian((Librarian) user);
            System.out.println("Librarian account created for: " + user.getUsername());
        } else {
            System.out.println("Error: Cannot create generic User or Admin via this method.");
        }
    }

    public void deleteUser(String userId) {
        if (userId == null) return;
        library.deleteUser(userId);
        System.out.println("User " + userId + " deleted.");
    }

    public User searchUser(String userId) {
        if (userId == null) return null;
        for (Patron p : library.getPatrons()) {
            if (p.getUsername().equalsIgnoreCase(userId)) return p;
        }
        for (Librarian l : library.getLibrarians()) {
            if (l.getUsername().equalsIgnoreCase(userId)) return l;
        }
        return null;
    }

    public List<Patron> searchPatrons(String keyword) {
        List<Patron> result = new ArrayList<>();
        for (Patron p : library.getPatrons()) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())
                    || p.getEmail().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }

    public void updateUserPassword(String userId, String newPassword) {
        User u = searchUser(userId);
        if (u != null && newPassword != null && !newPassword.isEmpty()) {
            u.setPassword(newPassword);
            System.out.println("Password updated for user: " + userId);
        }
    }

    public void updatePatronInfo(String username, String newName, String newEmail) {
        User u = searchUser(username);
        if (u instanceof Patron) {
            Patron p = (Patron) u;
            if (newName != null && !newName.isEmpty()) p.setName(newName);
            if (newEmail != null && !newEmail.isEmpty()) p.setEmail(newEmail);
            System.out.println("Patron info updated for: " + username);
        }
    }

    public void updateLibrarianInfo(String username, String newUsername, String newPassword) {
        User u = searchUser(username);
        if (u instanceof Librarian) {
            if (newUsername != null && !newUsername.isEmpty()) u.setUsername(newUsername);
            if (newPassword != null && !newPassword.isEmpty()) u.setPassword(newPassword);
            System.out.println("Librarian info updated for: " + username);
        }
    }

    public void addBook(Book book) {
        if (book != null) {
            library.addBook(book);
            System.out.println("Book " + book.getTitle() + " added.");
        }
    }

    public void updateBook(Book updatedBook) {
        if (updatedBook == null) return;
        Book b = library.findBookById(updatedBook.getId());
        if (b != null) {
            b.setTitle(updatedBook.getTitle());
            b.setAuthor(updatedBook.getAuthor());
            b.setGenre(updatedBook.getGenre());
            b.setSummary(updatedBook.getSummary());
            b.setPublishYear(updatedBook.getPublishYear());
            System.out.println("Book " + updatedBook.getId() + " updated.");
        } else {
            System.out.println("Book " + updatedBook.getId() + " not found.");
        }
    }

    public void deleteBook(String bookId) {
        if (bookId == null) return;
        if (library.removeBook(bookId)) {
            System.out.println("Book " + bookId + " removed.");
        } else {
            System.out.println("Book " + bookId + " not found.");
        }
    }

    public Book searchBook(String bookId) {
        if (bookId == null) return null;
        return library.findBookById(bookId);
    }

    public List<Book> searchBooks(String keyword) {
        List<Book> result = new ArrayList<>();
        for (Book b : library.listBooks()) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())
                    || b.getAuthor().toLowerCase().contains(keyword.toLowerCase())
                    || b.getGenre().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public List<Book> filterBooksByGenre(String genre) {
        List<Book> result = new ArrayList<>();
        for (Book b : library.listBooks()) {
            if (b.getGenre().equalsIgnoreCase(genre)) result.add(b);
        }
        return result;
    }

    public List<Book> filterBooksByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : library.listBooks()) {
            if (b.getAuthor().equalsIgnoreCase(author)) result.add(b);
        }
        return result;
    }

    public List<Book> filterBooksByYear(int year) {
        List<Book> result = new ArrayList<>();
        for (Book b : library.listBooks()) {
            if (b.getPublishYear() == year) result.add(b);
        }
        return result;
    }

    public void updateBookStatus(String bookId, Availability status) {
        Book b = searchBook(bookId);
        if (b != null) {
            b.setAvailability(status);
            System.out.println("Book " + bookId + " status updated to " + status);
        } else {
            System.out.println("Book " + bookId + " not found.");
        }
    }

    public void updateAdminUsername(String newUsername) {
        if (newUsername != null && !newUsername.isEmpty()) {
            setUsername(newUsername);
            System.out.println("Admin username updated.");
        }
    }

    public void updateAdminPassword(String newPassword) {
        if (newPassword != null && !newPassword.isEmpty()) {
            setPassword(newPassword);
            System.out.println("Admin password updated.");
        }
    }
}
