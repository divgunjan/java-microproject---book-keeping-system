/** A report for an item that was found. */
public class FoundItem extends Item {
    private static final long serialVersionUID = 1L;

    public FoundItem(int id, String name, String description, String location) {
        super(id, name, description, location); // reuse the parent constructor
    }

    @Override
    public void displayReport() {
        printDetails("FOUND ITEM", "Found at   ");
    }
}
