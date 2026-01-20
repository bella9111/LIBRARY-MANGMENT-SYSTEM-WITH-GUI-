package LibraryGUI;

import LibraryModels.*;

public class LibraryAppStarter {

    private static ConcreteLibrary library;

    public static ConcreteLibrary getLibrary() {
        if (library == null) {
            library = new ConcreteLibrary();
            if (library.listBooks().isEmpty() && library.getPatrons().isEmpty() && library.getLibrarians().isEmpty()) {
                populateInitialData(library);
            }
        }
        return library;
    }

    private static void populateInitialData(ConcreteLibrary lib) {

        Librarian libUser = new Librarian("lib101", "libpass", lib);
        lib.addLibrarian(libUser);

        lib.addBook(new Book("The Java Handbook", "J. Gosling", "Programming", "A guide to Java programming", 2020, "B001"));
        lib.addBook(new Book("Data Structures 101", "A. Data", "Computer Science", "Introductory data structures", 2018, "B002"));
        lib.addBook(new Book("The Great Library", "M. Bookman", "Fiction", "A novel about a magical library", 2023, "B003"));

        Patron patronUser = new Patron("patron1", "patronpass", "Ali Ahmed", "ali@example.com", "555-1234");
        lib.addPatron(patronUser);

        Book bookToCheckout = lib.findBookById("B001");
        if (bookToCheckout != null) {
            lib.checkoutBook("B001");
            patronUser.recordCheckout(bookToCheckout);
        }

        System.out.println("Initial data populated.");
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}