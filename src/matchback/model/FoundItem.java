package matchback.model;

import java.time.LocalDate;

public class FoundItem extends ItemReport {
    public FoundItem(String id, String name, String category, String color,
                     String location, LocalDate date, String description,
                     String privateDetail, boolean returned) {
        super(id, name, category, color, location, date, description, privateDetail, returned);
    }

    @Override
    public String getType() { return "FOUND"; }
}
