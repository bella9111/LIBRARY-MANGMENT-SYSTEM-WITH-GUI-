package LibraryModels;

import java.io.*;

public class FileStorage {

    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + File.separator + "books.txt";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";


    public static void loadAll(ConcreteLibrary library) {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) dir.mkdirs();
            loadBooks(library);
            loadUsers(library);
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    private static void loadBooks(ConcreteLibrary library) {
        File f = new File(BOOKS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue;
                String id = parts[0];
                String title = parts[1];
                String author = parts[2];
                String genre = parts[3];
                String summary = parts[4];
                int year = 0;
                try {
                    year = Integer.parseInt(parts[5]);
                } catch (NumberFormatException ignored) {
                }
                String availStr = parts[6];
                Book b = new Book(title, author, genre, summary, year, id);
                try {
                    b.setAvailability(Availability.valueOf(availStr));
                } catch (Exception ignored) {
                }
                library.books.add(b);
            }
        } catch (IOException e) {
            System.out.println("Error reading books file: " + e.getMessage());
        }
    }

    private static void loadUsers(ConcreteLibrary library) {
        File f = new File(USERS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;
                String type = parts[0];
                String username = parts[1];
                String password = parts[2];

                switch (type.toUpperCase()) {
                    case "ADMIN":
                        library.admins.add(new Admin(username, password, library));
                        break;
                    case "LIBRARIAN":
                        library.librarians.add(new Librarian(username, password, library));
                        break;
                    case "PATRON":
                        String name = parts.length > 3 ? parts[3] : "";
                        String email = parts.length > 4 ? parts[4] : "";
                        String phone = parts.length > 5 ? parts[5] : "";
                        library.patrons.add(new Patron(username, password, name, email, phone));
                        break;
                    default:
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
        }
    }

    public static void saveAll(ConcreteLibrary library) {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) dir.mkdirs();
            saveBooks(library);
            saveUsers(library);
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void saveBooks(ConcreteLibrary library) {
        File f = new File(BOOKS_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            for (Book b : library.books) {
                String line = String.join("|",
                        safe(b.getId()), safe(b.getTitle()), safe(b.getAuthor()), safe(b.getGenre()), safe(b.getSummary()),
                        Integer.toString(b.getPublishYear()), b.getAvailability().name());
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    private static void saveUsers(ConcreteLibrary library) {
        File f = new File(USERS_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            for (Admin a : library.admins) {
                String line = String.join("|", "ADMIN", safe(a.getUsername()), safe(a.getPassword()));
                bw.write(line);
                bw.newLine();
            }
            for (Librarian l : library.librarians) {
                String line = String.join("|", "LIBRARIAN", safe(l.getUsername()), safe(l.getPassword()));
                bw.write(line);
                bw.newLine();
            }
            for (Patron p : library.patrons) {
                String line = String.join("|", "PATRON", safe(p.getUsername()), safe(p.getPassword()), safe(p.getName()), safe(p.getEmail()), safe(p.getPhone()));
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }
}
