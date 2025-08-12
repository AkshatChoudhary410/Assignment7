package src.main.java.com.chefswar.dishes;

import java.util.OptionalDouble;

public abstract class Dish {
    protected String id;
    protected String baseName; // original name
    protected double price;
    protected int ratingSum = 0;
    protected int ratingCount = 0;

    public Dish(String id, String name, double price) { this.id = id; this.baseName = name; this.price = price; }
    public String getId() { return id; }
    public String getBaseName() { return baseName; }
    public String getName() { return baseName; }
    public double getPrice() { return price; }
    public void setPrice(double p) { price = p; }
    public void addRating(int r) { ratingSum += r; ratingCount++; }
    public OptionalDouble getAverageRating() { if (ratingCount==0) return OptionalDouble.empty(); return OptionalDouble.of((double)ratingSum/ratingCount); }
    public abstract String getDisplayName();
}
