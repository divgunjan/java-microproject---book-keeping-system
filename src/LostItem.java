/** A report for an item that was lost. */
public class LostItem extends Item {
    private static final long serialVersionUID = 1L;

    public LostItem(int id, String name, String description, String location) {
        super(id, name, description, location); // reuse the parent constructor
    }

    @Override
    public void displayReport() {
        printDetails("LOST ITEM", "Lost at    ");
    }
}
