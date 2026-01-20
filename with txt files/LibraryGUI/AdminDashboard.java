package LibraryGUI;

import LibraryModels.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {

    private final Admin admin;
    private final ConcreteLibrary library;
    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    private JList<String> usersList;
    private DefaultListModel<String> usersListModel;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        this.library = LibraryAppStarter.getLibrary();
        initComponents();
        setLocationRelativeTo(null);
        loadBooks();
        loadUsers();
    }

    private void initComponents() {
        setTitle("Admin Dashboard - " + admin.getUsername());
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        Container cp = getContentPane();
        cp.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new Login().setVisible(true);
        });

        JButton editAdminBtn = new JButton("Edit My Credentials");
        editAdminBtn.addActionListener(e -> editAdminCredentials());

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topButtons.add(editAdminBtn);
        topButtons.add(logout);

        top.add(title, BorderLayout.CENTER);
        top.add(topButtons, BorderLayout.EAST);
        cp.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(6, 6));

        bookTableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Author", "Genre", "Year", "Availability"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(bookTableModel);
        JScrollPane tableScroll = new JScrollPane(bookTable);
        center.add(tableScroll, BorderLayout.CENTER);

        JPanel bookActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBookBtn = new JButton("Add Book");
        JButton updateBookBtn = new JButton("Update Book");
        JButton deleteBookBtn = new JButton("Delete Selected");
        JButton updateStatusBtn = new JButton("Update Status");
        JButton filterBtn = new JButton("Filter Books");
        JButton searchBookBtn = new JButton("Search Book");
        JButton loadAllBooksBtn = new JButton("Load All Books");

        addBookBtn.addActionListener(e -> addBookAction());
        updateBookBtn.addActionListener(e -> updateBookAction());
        deleteBookBtn.addActionListener(e -> deleteBookAction());
        updateStatusBtn.addActionListener(e -> updateStatusAction());
        filterBtn.addActionListener(e -> filterBooksAction());
        searchBookBtn.addActionListener(e -> searchBookAction());
        loadAllBooksBtn.addActionListener(e -> loadBooks());

        bookActions.add(addBookBtn);
        bookActions.add(updateBookBtn);
        bookActions.add(deleteBookBtn);
        bookActions.add(updateStatusBtn);
        bookActions.add(filterBtn);
        bookActions.add(searchBookBtn);
        bookActions.add(loadAllBooksBtn);

        center.add(bookActions, BorderLayout.SOUTH);
        cp.add(center, BorderLayout.CENTER);

        JPanel east = new JPanel(new BorderLayout(4, 4));
        east.setPreferredSize(new Dimension(300, 400));
        east.setBorder(BorderFactory.createTitledBorder("Users (Patrons & Librarians)"));

        usersListModel = new DefaultListModel<>();
        usersList = new JList<>(usersListModel);
        JScrollPane usersScroll = new JScrollPane(usersList);
        east.add(usersScroll, BorderLayout.CENTER);

        JPanel userActions = new JPanel(new GridLayout(0, 1, 4, 4));
        JButton createLibrarian = new JButton("Create Librarian");
        JButton createPatron = new JButton("Create Patron");
        JButton updateUser = new JButton("Update User");
        JButton deleteUser = new JButton("Delete User");
        JButton searchUser = new JButton("Search User");
        JButton loadAllUsersBtn = new JButton("Load All Users");

        createLibrarian.addActionListener(e -> createLibrarianAction());
        createPatron.addActionListener(e -> createPatronAction());
        updateUser.addActionListener(e -> updateUserAction());
        deleteUser.addActionListener(e -> deleteUserAction());
        searchUser.addActionListener(e -> searchUserAction());
        loadAllUsersBtn.addActionListener(e -> loadUsers());

        userActions.add(createLibrarian);
        userActions.add(createPatron);
        userActions.add(updateUser);
        userActions.add(deleteUser);
        userActions.add(searchUser);
        userActions.add(loadAllUsersBtn);

        east.add(userActions, BorderLayout.SOUTH);
        cp.add(east, BorderLayout.EAST);

        pack();
    }

    private void editAdminCredentials() {
        String newUsername = JOptionPane.showInputDialog(this, "New Username:", admin.getUsername());
        if (newUsername != null && !newUsername.trim().isEmpty()) {
            admin.updateAdminUsername(newUsername);
        }
        String newPassword = JOptionPane.showInputDialog(this, "New Password:");
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            admin.updateAdminPassword(newPassword);
        }
        JOptionPane.showMessageDialog(this, "Credentials updated successfully.");
        setTitle("Admin Dashboard - " + admin.getUsername());
    }

    private void loadBooks() {
        bookTableModel.setRowCount(0);
        ArrayList<Book> books = library.listBooks();
        for (Book b : books) {
            bookTableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(),
                b.getGenre(), b.getPublishYear(),
                b.getAvailability().toString()
            });
        }
    }

    private void loadUsers() {
        usersListModel.clear();
        for (Patron p : library.getPatrons()) {
            usersListModel.addElement("Patron: " + p.getUsername() + " (" + p.getName() + ")");
        }
        for (Librarian l : library.getLibrarians()) {
            usersListModel.addElement("Librarian: " + l.getUsername());
        }
    }

    private void addBookAction() {
        String id = JOptionPane.showInputDialog(this, "Book ID:");
        if (id == null || id.trim().isEmpty()) return;
        String title = JOptionPane.showInputDialog(this, "Title:");
        if (title == null) return;
        String author = JOptionPane.showInputDialog(this, "Author:");
        if (author == null) return;
        String genre = JOptionPane.showInputDialog(this, "Genre:");
        if (genre == null) return;
        String yearStr = JOptionPane.showInputDialog(this, "Publish Year:");
        int year = 0; try { year = Integer.parseInt(yearStr); } catch(Exception ignored) {}
        String summary = JOptionPane.showInputDialog(this, "Summary:");
        Book b = new Book(title, author, genre, summary==null?"":summary, year, id);
        admin.addBook(b);
        loadBooks();
    }

    private void updateBookAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book"); return;}
        String id = (String) bookTableModel.getValueAt(sel,0);
        Book b = admin.searchBook(id);
        if(b==null) return;

        String title = JOptionPane.showInputDialog(this,"New Title:",b.getTitle());
        String author = JOptionPane.showInputDialog(this,"New Author:",b.getAuthor());
        String genre = JOptionPane.showInputDialog(this,"New Genre:",b.getGenre());
        String yearStr = JOptionPane.showInputDialog(this,"New Publish Year:",b.getPublishYear());
        String summary = JOptionPane.showInputDialog(this,"New Summary:",b.getSummary());

        int year = b.getPublishYear();
        try { year = Integer.parseInt(yearStr);} catch(Exception ignored){}

        Book updated = new Book(title,author,genre,summary,year,id);
        admin.updateBook(updated);
        loadBooks();
    }

    private void deleteBookAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book"); return;}
        String id = (String) bookTableModel.getValueAt(sel,0);
        admin.deleteBook(id);
        loadBooks();
    }

    private void updateStatusAction() {
        int sel = bookTable.getSelectedRow();
        if(sel==-1){ JOptionPane.showMessageDialog(this,"Select a book"); return;}
        String id = (String) bookTableModel.getValueAt(sel,0);

        Availability[] vals = Availability.values();
        String choice = (String) JOptionPane.showInputDialog(
                this,"Choose status:","Update Status",JOptionPane.PLAIN_MESSAGE,null,vals,vals[0]);
        if(choice==null) return;
        admin.updateBookStatus(id, Availability.valueOf(choice));
        loadBooks();
    }

    private void filterBooksAction() {
        String[] options = {"Genre","Author","Year"};
        String c = (String) JOptionPane.showInputDialog(this,"Filter by:","Filters",JOptionPane.PLAIN_MESSAGE,null,options,options[0]);
        if(c==null) return;

        java.util.List<Book> filtered = null;
        switch(c){
            case "Genre": String g = JOptionPane.showInputDialog(this,"Enter Genre:"); filtered = admin.filterBooksByGenre(g); break;
            case "Author": String a = JOptionPane.showInputDialog(this,"Enter Author:"); filtered = admin.filterBooksByAuthor(a); break;
            case "Year": String y = JOptionPane.showInputDialog(this,"Enter Year:");
                try{ filtered = admin.filterBooksByYear(Integer.parseInt(y)); }catch(Exception ex){ JOptionPane.showMessageDialog(this,"Invalid year"); return; }
                break;
        }
        if(filtered==null) return;
        bookTableModel.setRowCount(0);
        for(Book b:filtered){
            bookTableModel.addRow(new Object[]{b.getId(),b.getTitle(),b.getAuthor(),b.getGenre(),b.getPublishYear(),b.getAvailability().toString()});
        }
    }

    private void searchBookAction() {
        String keyword = JOptionPane.showInputDialog(this,"Enter keyword to search in Title/Author/Genre:");
        if(keyword==null || keyword.trim().isEmpty()) return;
        java.util.List<Book> result = admin.searchBooks(keyword);
        if(result.isEmpty()){ JOptionPane.showMessageDialog(this,"No books found"); return;}
        bookTableModel.setRowCount(0);
        for(Book b:result){
            bookTableModel.addRow(new Object[]{b.getId(),b.getTitle(),b.getAuthor(),b.getGenre(),b.getPublishYear(),b.getAvailability().toString()});
        }
    }

    private void createLibrarianAction(){
        String username = JOptionPane.showInputDialog(this,"Librarian Username:");
        if(username==null || username.trim().isEmpty()) return;
        String password = JOptionPane.showInputDialog(this,"Password:");
        if(password==null) return;
        Librarian l = new Librarian(username,password,library);
        admin.createUser(l);
        loadUsers();
    }

    private void createPatronAction(){
        String username = JOptionPane.showInputDialog(this,"Patron Username:");
        if(username==null || username.trim().isEmpty()) return;
        String password = JOptionPane.showInputDialog(this,"Password:");
        if(password==null) return;
        String name = JOptionPane.showInputDialog(this,"Full Name:");
        if(name==null) name=username;
        String email = JOptionPane.showInputDialog(this,"Email:");
        if(email==null) email="";
        Patron p = new Patron(username,password,name,email,"");
        admin.createUser(p);
        loadUsers();
    }

    private void updateUserAction(){
        String sel = usersList.getSelectedValue();
        if(sel==null){ JOptionPane.showMessageDialog(this,"Select a user"); return;}
        String username = sel.split(":")[1].trim().split(" ")[0];

        User u = admin.searchUser(username);
        if(u instanceof Patron){
            String newName = JOptionPane.showInputDialog(this,"New Name:",((Patron) u).getName());
            String newEmail = JOptionPane.showInputDialog(this,"New Email:",((Patron) u).getEmail());
            String newPass = JOptionPane.showInputDialog(this,"New Password (leave empty if unchanged):");
            admin.updatePatronInfo(username,newName,newEmail);
            if(newPass!=null && !newPass.isEmpty()) admin.updateUserPassword(username,newPass);
        }else if(u instanceof Librarian){
            String newUsername = JOptionPane.showInputDialog(this,"New Username:",u.getUsername());
            String newPass = JOptionPane.showInputDialog(this,"New Password:",u.getPassword());
            admin.updateLibrarianInfo(username,newUsername,newPass);
        }
        loadUsers();
    }

    private void deleteUserAction(){
        String sel = usersList.getSelectedValue();
        if(sel==null){ JOptionPane.showMessageDialog(this,"Select a user"); return;}
        String username = sel.split(":")[1].trim().split(" ")[0];
        admin.deleteUser(username);
        loadUsers();
    }

    private void searchUserAction(){
        String keyword = JOptionPane.showInputDialog(this,"Enter username, name, or email to search:");
        if(keyword==null || keyword.trim().isEmpty()) return;
        java.util.List<Patron> patrons = admin.searchPatrons(keyword);
        usersListModel.clear();
        for(Patron p:patrons){
            usersListModel.addElement("Patron: "+p.getUsername()+" ("+p.getName()+")");
        }
        for(Librarian l:library.getLibrarians()){
            if(l.getUsername().toLowerCase().contains(keyword.toLowerCase())){
                usersListModel.addElement("Librarian: "+l.getUsername());
            }
        }
    }
}
