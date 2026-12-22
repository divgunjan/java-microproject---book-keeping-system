import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console menu: takes input and calls the other classes. */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ItemRegister<Item> register = new ItemRegister<>();
    private static final FileHandler fileHandler = new FileHandler("data/items.dat");

    public static void main(String[] args) {
        try {
            for (Item item : fileHandler.load()) {
                if (!register.add(item)) {
                    throw new IllegalStateException("Duplicate item ID " + item.getId() + " in saved records.");
                }
            }
        } catch (IOException | ClassNotFoundException | IllegalStateException | SecurityException e) {
            // Stop here: continuing would overwrite the old records
            System.out.println("Could not read saved records: " + e.getMessage());
            return;
        }

        try {
            runMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed; attempting to persist current records.");
            save();
        }
        System.out.println("Goodbye!");
    }

    private static void runMenu() {
        while (true) {
            System.out.println("\n===== Campus Lost and Found =====");
            System.out.println("1. Report Lost Item");
            System.out.println("2. Report Found Item");
            System.out.println("3. Search Item by ID");
            System.out.println("4. Mark Item as Returned");
            System.out.println("5. Display All Open Reports");
            System.out.println("6. Exit");

            switch (readNumber("Enter choice: ", 1, 6)) {
                case 1: report(true); break;
                case 2: report(false); break;
                case 3: search(); break;
                case 4: markReturned(); break;
                case 5: showOpen(); break;
                case 6:
                    if (save()) {
                        return;
                    }
                    System.out.println("Exit cancelled because the records were not saved. Resolve the file error and try again.");
                    break;
                default: throw new IllegalStateException("Validated menu choice was out of range.");
            }
        }
    }

    private static void report(boolean lost) {
        String name = readText("Item name: ", InputValidator::validateName);
        String description = readText("Description: ", InputValidator::validateDescription);
        String location = readText(lost ? "Where was it lost? " : "Where was it found? ", InputValidator::validateLocation);
        int id = register.generateId();

        // A parent-type variable can hold either child object (polymorphism)
        try {
            Item item = lost
                    ? new LostItem(id, name, description, location)
                    : new FoundItem(id, name, description, location);
            if (!register.add(item)) {
                throw new IllegalStateException("Generated item ID was already in use.");
            }
            if (save()) {
                System.out.println("Report added and saved. Item ID: " + id);
            } else {
                System.out.println("Report added in memory but not saved. Do not exit until saving succeeds. Item ID: " + id);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Could not add report: " + e.getMessage());
        }
    }

    private static void search() {
        Item item = register.findById(readNumber("Item ID: ", InputValidator.MIN_ITEM_ID, Integer.MAX_VALUE));
        if (item == null) {
            System.out.println("No item with that ID.");
        } else {
            item.displayReport(); // Java picks the Lost or Found version
        }
    }

    private static void markReturned() {
        Item item = register.findById(readNumber("Item ID: ", InputValidator.MIN_ITEM_ID, Integer.MAX_VALUE));
        if (item == null) {
            System.out.println("No item with that ID.");
        } else if (item.getStatus() == ItemStatus.RETURNED) {
            System.out.println("This item is already marked as returned.");
        } else {
            try {
                item.setStatus(ItemStatus.RETURNED);
                if (save()) {
                    System.out.println("Item marked as RETURNED and saved.");
                } else {
                    System.out.println("Item marked as RETURNED in memory but not saved. Do not exit until saving succeeds.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Could not update item status: " + e.getMessage());
            }
        }
    }

    private static void showOpen() {
        List<Item> open = register.getOpenItems();
        if (open.isEmpty()) {
            System.out.println("There are no open reports.");
        }
        for (Item item : open) {
            item.displayReport();
        }
    }

    /** Returns false on persistence failure so explicit exit can be blocked safely. */
    private static boolean save() {
        try {
            fileHandler.save(register.getAll());
            return true;
        } catch (IOException e) {
            System.out.println("Warning: could not save: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            System.out.println("Warning: could not save because the records or file access are invalid: " + e.getMessage());
            return false;
        }
    }

    /** Repeats the question until the value passes the shared field validation rules. */
    private static String readText(String prompt, java.util.function.Function<String, String> validator) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            try {
                return validator.apply(text);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /** Reads one complete line, avoiding Scanner token/newline mismatch and integer overflow. */
    private static int readNumber(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            try {
                return InputValidator.parseWholeNumber(text, "Value", minimum, maximum);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
