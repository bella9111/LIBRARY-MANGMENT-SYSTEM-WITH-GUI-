Library App — Text-file Persistence

This project stores library data in plain text files under the `data/` directory.

Files and formats

- data/books.txt
  - Format per line: id|title|author|genre|summary|year|availability
  - Example: B001|The Java Handbook|J. Gosling|Programming|A guide to Java programming|2020|AVAILABLE

- data/users.txt
  - Format per line by type:
    - Admin/Librarian: TYPE|username|password  (TYPE = ADMIN or LIBRARIAN)
    - Patron: TYPE|username|password|name|email|phone
  - Example: PATRON|patron1|patronpass|Ali Ahmed|ali@example.com|555-1234

How the app uses these files

- `LibraryModels/FileStorage.java` reads `data/books.txt` and `data/users.txt` on startup via `FileStorage.loadAll(library)` and writes updates via `FileStorage.saveAll(library)`.
- `ConcreteLibrary` calls `FileStorage.saveAll(this)` after mutations (add/remove books, users, checkout/return, reservations).

Compile & run (from project root)

Windows PowerShell:

```powershell
javac -d out LibraryModels\*.java LibraryGUI\*.java
java -cp out LibraryGUI.LibraryAppStarter
```

Notes

- The `data/` directory is created automatically if missing.
- If you prefer JSON/CSV, I can convert the storage format.
