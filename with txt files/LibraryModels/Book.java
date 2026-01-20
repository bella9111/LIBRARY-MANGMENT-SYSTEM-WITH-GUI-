package LibraryModels;


public class Book {
    private String title;
    private String author;
    private String genre;
    private String summary;
    private Availability availability;
    private int publishYear;
    private String id;
    private static int numOfBooks;


    public Book(String title, String author, String genre, String summary, int publishYear, String id) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.summary = summary;
        this.publishYear = publishYear;
        this.id = id;
        this.availability = Availability.AVAILABLE;
        numOfBooks++;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getSummary() {
        return summary;
    }

    public int getPublishYear() {
        return publishYear;
    }

    public String getId() {
        return id;
    }

    public Availability getAvailability() {
        return availability;
    }

    public static int getNumOfBooks() {
        return numOfBooks;
    }

    public void setAvailability(Availability availability) {
        this.availability = availability;
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
    }

    public void setAuthor(String newAuthor) {
        this.author = newAuthor;
    }

    public void setGenre(String newGenre) {
        this.genre = newGenre;
    }

    public void setSummary(String newSummary) {
        this.summary = newSummary;
    }

    public void setPublishYear(int newPublishYear) {
        this.publishYear = newPublishYear;
    }

    public static void setNumOfBooks(int newNumOfBooks) {
        if (newNumOfBooks >= 0) {
            numOfBooks = newNumOfBooks;
        }
    }

    public void setId(String newId) {
        this.id = newId;
    }

}