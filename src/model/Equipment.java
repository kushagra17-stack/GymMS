package model;

public class Equipment {
    private int id;
    private String name;
    private int quantity;
    private String condition; // Good, Fair, Needs Repair
    private String lastServiced;
    private String category;

    public Equipment() {}

    public Equipment(int id, String name, int quantity, String condition, String lastServiced, String category) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.condition = condition;
        this.lastServiced = lastServiced;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getLastServiced() { return lastServiced; }
    public void setLastServiced(String lastServiced) { this.lastServiced = lastServiced; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return id + "|" + name + "|" + quantity + "|" + condition + "|" + lastServiced + "|" + category;
    }

    public static Equipment fromString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        Equipment e = new Equipment();
        e.id = Integer.parseInt(p[0].trim());
        e.name = p[1].trim();
        e.quantity = Integer.parseInt(p[2].trim());
        e.condition = p[3].trim();
        e.lastServiced = p[4].trim();
        e.category = p[5].trim();
        return e;
    }
}
