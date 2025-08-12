package src.main.java.com.chefswar.orders;

import src.main.java.com.chefswar.users.Customer;
import src.main.java.com.chefswar.restaurants.Restaurant;
import src.main.java.com.chefswar.dishes.Dish;

import java.util.*;

public class Order {

    private static final double GST = 0.05;
    private String id;
    private Customer customer;
    private Restaurant restaurant;
    private List<Dish> items = new ArrayList<>();
    private String status = "PLACED";
    private Date placed = new Date();

    public Order(String id, Customer c, Restaurant r) { this.id = id; this.customer = c; this.restaurant = r; }
    public String getId() { return id; }
    public void addItem(Dish d) { items.add(d); }
    public List<Dish> getItems() { return Collections.unmodifiableList(items); }
    public String getStatus() { return status; }
    public double getSubTotal() { return items.stream().mapToDouble(Dish::getPrice).sum(); }
    public double getDiscount() { return Math.round(restaurant.getDiscountStrategy().applyDiscount(getSubTotal(), this) * 100.0)/100.0; }
    public double getTotal() { double sub = getSubTotal(); double disc = getDiscount(); double tax = (sub - disc) * GST; return Math.round((sub - disc + tax)*100.0)/100.0; }
    public void printBill() {
        System.out.println("\n---- BILL ----");
        items.forEach(d -> System.out.printf(" - %s : Rs %.2f\n", d.getDisplayName(), d.getPrice()));
        System.out.printf("Base: Rs %.2f\n", getSubTotal());
        System.out.printf("Discount: Rs %.2f\n", getDiscount());
        System.out.printf("GST(5%%): Rs %.2f\n", Math.round((getSubTotal()-getDiscount())*0.05*100.0)/100.0);
        System.out.printf("TOTAL: Rs %.2f\n", getTotal());
        System.out.println("--------------\n");
    }
}
