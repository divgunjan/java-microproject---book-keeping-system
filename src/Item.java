import java.io.Serializable;
import java.time.LocalDate;

/**
 * Common data of every report. Abstract because a report is always
 * either "lost" or "found", never just an "item".
 */
public abstract class Item implements Serializable {
    private static final long serialVersionUID = 1L; // version of the saved format

    // private = encapsulation; final = cannot change after creation
    private final int id;
    private final LocalDate reportDate;
    private String name;
    private String description;
    private String location;
    private ItemStatus status;

    protected Item(int id, String name, String description, String location) {
        if (id < InputValidator.MIN_ITEM_ID) {
            throw new IllegalArgumentException("Item ID must be at least " + InputValidator.MIN_ITEM_ID + ".");
        }
        this.id = id;
        this.name = InputValidator.validateName(name);
        this.description = InputValidator.validateDescription(description);
        this.location = InputValidator.validateLocation(location);
        this.reportDate = LocalDate.now();
        this.status = ItemStatus.OPEN;
    }

    public int getId() { return id; }
    public LocalDate getReportDate() { return reportDate; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public ItemStatus getStatus() { return status; }

    public void setName(String name) { this.name = InputValidator.validateName(name); }
    public void setDescription(String description) { this.description = InputValidator.validateDescription(description); }
    public void setLocation(String location) { this.location = InputValidator.validateLocation(location); }

    /** Status changes are one-way: an item can be returned once, but never reopened. */
    public void setStatus(ItemStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Item status cannot be null.");
        }
        if (this.status == null || (this.status != status
                && !(this.status == ItemStatus.OPEN && status == ItemStatus.RETURNED))) {
            throw new IllegalStateException("Invalid item status transition: " + this.status + " to " + status + ".");
        }
        this.status = status;
    }

    /** Re-checks invariants at collection and persistence boundaries (including deserialized objects). */
    void validateForPersistence() {
        InputValidator.validateItem(this);
    }

    /** Each subclass must say how it is displayed. */
    public abstract void displayReport();

    /** Shared printing code, so the subclasses do not repeat it. */
    protected void printDetails(String heading, String locationLabel) {
        System.out.println("\n--- " + heading + " ---");
        System.out.println("ID          : " + id);
        System.out.println("Name        : " + name);
        System.out.println("Description : " + description);
        System.out.println(locationLabel + " : " + location);
        System.out.println("Reported on : " + reportDate);
        System.out.println("Status      : " + status);
    }
}
