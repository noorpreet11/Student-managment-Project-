public class MaintenanceCategory {
    private int categoryId;
    private String categoryName;
    private String description;

    public MaintenanceCategory(int categoryId, String categoryName, String description) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("%-4d %-12s %s", categoryId, categoryName, description);
    }
}
