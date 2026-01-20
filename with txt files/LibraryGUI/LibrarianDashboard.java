package LibraryGUI;

import LibraryModels.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class LibrarianDashboard extends JFrame {

    private final Librarian librarian;
    private final ConcreteLibrary library;

    private JTable bookTable;
    private DefaultTableModel bookTableModel;

    public LibrarianDashboard(Librarian librarian) {
        this.librarian = librarian;
        this.library = LibraryAppStarter.getLibrary();
        initComponents();
        setLocationRelativeTo(null);
        loadAllBooks();
    }

    private void initComponents() {
        setTitle("Librarian Dashboard - " + librarian.getUsername());
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        Container cp = getContentPane();
        cp.setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Librarian Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { dispose(); new Login().setVisible(true); });
        top.add(title, BorderLayout.CENTER);
        top.add(logout, BorderLayout.EAST);
        cp.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(6,6));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton viewAllBtn = new JButton("View All");
        searchBtn.addActionListener(e -> searchBooks(searchField.getText()));
        viewAllBtn.addActionListener(e -> loadAllBooks());
        JButton editInfoBtn = new JButton("Edit My Info");
        editInfoBtn.addActionListener(e -> editInfoAction());

        searchPanel.add(new JLabel("Search (Title/Author/Genre):"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(viewAllBtn);
        searchPanel.add(editInfoBtn);
        center.add(searchPanel, BorderLayout.NORTH);

        bookTableModel = new DefaultTableModel(new String[]{"ID","Title","Author","Genre","Year","Availability"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(bookTableModel);
        center.add(new JScrollPane(bookTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton checkoutBtn = new JButton("Checkout For Patron");
        JButton returnBtn = new JButton("Return For Patron");
        JButton reserveBtn = new JButton("Reserve For Patron");
        checkoutBtn.addActionListener(e -> checkoutForPatronAction());
        returnBtn.addActionListener(e -> returnForPatronAction());
        reserveBtn.addActionListener(e -> reserveForPatronAction());
        actions.add(checkoutBtn);
        actions.add(returnBtn);
        actions.add(reserveBtn);
        center.add(actions, BorderLayout.SOUTH);

        cp.add(center, BorderLayout.CENTER);
        pack();
    }

    private void loadAllBooks() { searchBooks(""); }

    private void searchBooks(String keyword) {
        ArrayList<Book> books = library.search(keyword == null ? "" : keyword);
        bookTableModel.setRowCount(0);
        for (Book b : books) {
            bookTableModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(), b.getPublishYear(), b.getAvailability()
            });
        }
    }

    private void checkoutForPatronAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book to checkout."); return; }
        String bookId = (String) bookTableModel.getValueAt(sel,0);
        String username = JOptionPane.showInputDialog(this,"Enter patron username to checkout for:");
        if(username==null || username.trim().isEmpty()) return;
        Patron p = library.findPatronByUsername(username.trim());
        if(p==null){ JOptionPane.showMessageDialog(this,"Patron not found."); return; }
        librarian.checkoutForPatron(bookId,p);
        loadAllBooks();
    }

    private void returnForPatronAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book to return."); return; }
        String bookId = (String) bookTableModel.getValueAt(sel,0);
        String username = JOptionPane.showInputDialog(this,"Enter patron username who returns the book:");
        if(username==null || username.trim().isEmpty()) return;
        Patron p = library.findPatronByUsername(username.trim());
        if(p==null){ JOptionPane.showMessageDialog(this,"Patron not found."); return; }
        librarian.returnBook(bookId,p);
        loadAllBooks();
    }

    private void reserveForPatronAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book to reserve."); return; }
        String bookId = (String) bookTableModel.getValueAt(sel,0);
        String username = JOptionPane.showInputDialog(this,"Enter patron username to reserve for:");
        if(username==null || username.trim().isEmpty()) return;
        Patron p = library.findPatronByUsername(username.trim());
        if(p==null){ JOptionPane.showMessageDialog(this,"Patron not found."); return; }
        librarian.reserveBook(bookId,p);
        loadAllBooks();
    }

    private void editInfoAction() {
        String email = JOptionPane.showInputDialog(this,"Enter new email:",librarian.getEmail());
        if(email!=null && !email.isEmpty()) librarian.setEmail(email);

        String phone = JOptionPane.showInputDialog(this,"Enter new phone:",librarian.getPhone());
        if(phone!=null && !phone.isEmpty()) librarian.setPhone(phone);

        String[] options = {"Email","SMS","None"};
        String pref = (String) JOptionPane.showInputDialog(this,
                "Notification Preference:",
                "Preferences",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                librarian.getNotificationPreference());
        if(pref!=null) librarian.setNotificationPreference(pref);

        JOptionPane.showMessageDialog(this,"Info updated successfully!");
    }
}
