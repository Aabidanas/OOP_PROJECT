package matchback.model;

/** Shared category names keep new reports consistent and support older CSV values. */
public final class ItemCategory {
    private ItemCategory() { }

    public static String[] options() {
        return new String[]{"Accessories", "Bags", "Electronics", "Keys", "Clothing",
            "Books & Stationery", "Documents", "Other"};
    }

    public static String normalize(String value) {
        String category = value.trim();
        if (category.equalsIgnoreCase("accessory") || category.equalsIgnoreCase("accessories")) return "Accessories";
        if (category.equalsIgnoreCase("bag") || category.equalsIgnoreCase("bags")) return "Bags";
        if (category.equalsIgnoreCase("electronic") || category.equalsIgnoreCase("electronics")) return "Electronics";
        if (category.equalsIgnoreCase("key") || category.equalsIgnoreCase("keys")) return "Keys";
        if (category.equalsIgnoreCase("clothes") || category.equalsIgnoreCase("clothing")) return "Clothing";
        if (category.equalsIgnoreCase("book") || category.equalsIgnoreCase("books")
                || category.equalsIgnoreCase("stationery") || category.equalsIgnoreCase("books & stationery"))
            return "Books & Stationery";
        if (category.equalsIgnoreCase("document") || category.equalsIgnoreCase("documents")) return "Documents";
        if (category.equalsIgnoreCase("other")) return "Other";
        // Preserve an unfamiliar category from an existing report rather than discarding it.
        return category;
    }
}
