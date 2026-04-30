package model;

public class Plan {
    private int id;
    private String name;
    private double price;
    private int durationMonths;
    private String description;

    public Plan() {}

    public Plan(int id, String name, double price, int durationMonths, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.durationMonths = durationMonths;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return id + "|" + name + "|" + price + "|" + durationMonths + "|" + description;
    }

    public static Plan fromString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 5) return null;
        Plan pl = new Plan();
        pl.id = Integer.parseInt(p[0].trim());
        pl.name = p[1].trim();
        pl.price = Double.parseDouble(p[2].trim());
        pl.durationMonths = Integer.parseInt(p[3].trim());
        pl.description = p[4].trim();
        return pl;
    }
}
