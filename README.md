# Campus Lost and Found

A Java console app for reporting and managing campus lost-and-found items.

## Architecture

![Campus Lost and Found architecture](src/architecture.svg)

## Run

From the project root (the folder containing `src` and `data`), compile and launch:

```powershell
javac -d out src\Main.java src\Item.java src\LostItem.java src\FoundItem.java src\ItemStatus.java src\ItemRegister.java src\InputValidator.java src\FileHandler.java
java -cp out Main
```

Requires a JDK. Saved reports are stored in `data/items.dat`; the app creates the file/folder as needed.

## Input and output

Choose a menu option by entering its number:

1. Report a lost item; enter its name, description, and lost location.
2. Report a found item; enter its name, description, and found location.
3. Search by item ID.
4. Mark an item as returned by ID.
5. Display all open reports.
6. Exit.

Names and locations must be non-empty (up to 80 and 120 characters); descriptions must be non-empty (up to 500 characters). IDs are assigned automatically. The console displays report details, validation messages, and save status. Reports are saved after changes and on exit.
