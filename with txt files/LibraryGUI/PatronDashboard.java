package LibraryGUI;

import LibraryModels.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PatronDashboard extends JFrame {

    private final Patron currentUser;
    private final ConcreteLibrary library;

    private JTable bookTable;
    private JTextField searchField;
    private DefaultListModel<String> checkoutsListModel;
    private JList<String> checkoutsList;
    private JLabel welcomeLabel;

    public PatronDashboard(Patron patron) {
        this.currentUser = patron;
        this.library = LibraryAppStarter.getLibrary();
        initComponents();
        setLocationRelativeTo(null);
        welcomeLabel.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getUsername() + ")");
        loadAllBooks();
        loadCurrentCheckouts();
        showNotifications(); 
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Patron Dashboard");
        setSize(1000, 500);
        Container cp = getContentPane();
        cp.setLayout(new BorderLayout(10,10));

        JPanel northPanel = new JPanel(new BorderLayout());
        welcomeLabel = new JLabel("", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { dispose(); new Login().setVisible(true); });
        northPanel.add(welcomeLabel, BorderLayout.CENTER);
        northPanel.add(logoutBtn, BorderLayout.EAST);
        cp.add(northPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10,10));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton viewAllBtn = new JButton("View All");
        JButton editInfoBtn = new JButton("Edit Info");
        JButton historyBtn = new JButton("View History");
        JButton notificationsBtn = new JButton("View Notifications");

        searchBtn.addActionListener(e -> searchBooksAction(searchField.getText()));
        viewAllBtn.addActionListener(e -> loadAllBooks());
        editInfoBtn.addActionListener(e -> editInfoAction());
        historyBtn.addActionListener(e -> viewHistoryAction());
        notificationsBtn.addActionListener(e -> showNotifications());

        searchPanel.add(new JLabel("Search (Title / Author / Genre):"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(viewAllBtn);
        searchPanel.add(editInfoBtn);
        searchPanel.add(historyBtn);
        searchPanel.add(notificationsBtn);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        bookTable = new JTable();
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(bookTable);
        centerPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel();
        JButton reserveBtn = new JButton("Reserve Selected Book");
        reserveBtn.addActionListener(e -> reserveBookAction());
        actionPanel.add(reserveBtn);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        cp.add(centerPanel, BorderLayout.CENTER);

        checkoutsListModel = new DefaultListModel<>();
        checkoutsList = new JList<>(checkoutsListModel);
        JScrollPane checkoutsScroll = new JScrollPane(checkoutsList);
        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.setPreferredSize(new Dimension(300,100));
        eastPanel.setBorder(BorderFactory.createTitledBorder("Your Checkouts (ID : Due Date)"));
        JButton renewBtn = new JButton("Renew Selected");
        renewBtn.addActionListener(e -> renewBookAction());
        eastPanel.add(checkoutsScroll, BorderLayout.CENTER);
        eastPanel.add(renewBtn, BorderLayout.SOUTH);
        cp.add(eastPanel, BorderLayout.EAST);
    }

    private void loadAllBooks() { searchBooksAction(""); }

    private void searchBooksAction(String keyword) {
        ArrayList<Book> books = library.search(keyword);
        String[] columns = {"ID","Title","Author","Genre","Summary","Year","Availability"};
        DefaultTableModel model = new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        for(Book b: books) model.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(),
                b.getGenre(), b.getSummary(), b.getPublishYear(),
                b.getAvailability()
        });
        bookTable.setModel(model);
    }

    private void reserveBookAction() {
        int row = bookTable.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select a book first.","Error",JOptionPane.ERROR_MESSAGE); return; }
        String bookId = (String) bookTable.getValueAt(row,0);
        currentUser.reserveBook(bookId, library);
        loadAllBooks();
    }

    private void loadCurrentCheckouts() {
        checkoutsListModel.clear();
        currentUser.getCheckedOutBooks().forEach((book,date)-> checkoutsListModel.addElement(book.getId() + " - Due: " + date));
    }

    private void renewBookAction() {
        int index = checkoutsList.getSelectedIndex();
        if(index==-1){ JOptionPane.showMessageDialog(this,"Select a book to renew.","Error",JOptionPane.ERROR_MESSAGE); return; }
        String item = checkoutsList.getSelectedValue();
        String bookId = item.substring(0,item.indexOf("-")).trim();
        Book book = library.findBookById(bookId);
        if(book!=null){ currentUser.renewBook(book); loadCurrentCheckouts(); }
    }

    private void editInfoAction() {
        String name = JOptionPane.showInputDialog(this,"Enter new name:",currentUser.getName());
        if(name!=null&&!name.isEmpty()) currentUser.setName(name);
        String email = JOptionPane.showInputDialog(this,"Enter new email:",currentUser.getEmail());
        if(email!=null&&!email.isEmpty()) currentUser.setEmail(email);
        String phone = JOptionPane.showInputDialog(this,"Enter new phone:",currentUser.getPhone());
        if(phone!=null&&!phone.isEmpty()) currentUser.setPhone(phone);
        JOptionPane.showMessageDialog(this,"Info updated successfully!");
    }

    private void viewHistoryAction() {
        List<Book> history = currentUser.getHistory();
        if(history.isEmpty()){ JOptionPane.showMessageDialog(this,"No borrowing history yet."); return; }
        StringBuilder sb = new StringBuilder();
        for(Book book: history) sb.append(book.getId()).append(" - ").append(book.getTitle()).append("\n");
        JOptionPane.showMessageDialog(this,sb.toString(),"Borrowing History",JOptionPane.INFORMATION_MESSAGE);
    }

    private void showNotifications() {
        List<String> notes = currentUser.getNotifications();
        if(notes.isEmpty()){ JOptionPane.showMessageDialog(this,"No new notifications."); return; }
        StringBuilder sb = new StringBuilder();
        for(String n: notes) sb.append(n).append("\n");
        JOptionPane.showMessageDialog(this,sb.toString(),"Notifications",JOptionPane.INFORMATION_MESSAGE);
        currentUser.clearNotifications(); 
    }
}
