package src.main.java.com.chefswar.restaurants;

import com.chefswar.dishes.Dish;
import com.chefswar.orders.DiscountStrategy;
import java.util.*;

public class Restaurant implements PriceObserver {
    private String id;
    private String name;
    private Map<String, Dish> menu = new LinkedHashMap<>();
    private boolean blocked = false;
    private List<PriceObserver> observers = new ArrayList<>();
    private DiscountStrategy discountStrategy = new NoDiscount();
    private double totalRevenue = 0.0;

    public Restaurant(String id, String name) { this.id=id; this.name=name; }
    public String getId() { return id; }
    public String getName() { return name; }

    public synchronized void addDish(Dish d) { menu.put(d.getId(), d); checkMenuSize(); }
    public synchronized void removeDish(String id) { menu.remove(id); checkMenuSize(); }
    public synchronized Optional<Dish> findDishById(String id) { return Optional.ofNullable(menu.get(id)); }
    public synchronized Optional<Dish> findDishByName(String name) { return menu.values().stream().filter(d -> d.getBaseName().equalsIgnoreCase(name)).findFirst(); }
    public synchronized Collection<Dish> getMenu() { return Collections.unmodifiableCollection(menu.values()); }
    private void checkMenuSize() { if (menu.size() < 5) { blocked = true; System.out.println("[SYSTEM] " + name + " auto-blocked (menu < 5)"); } else blocked = false; }

    public void registerObserver(PriceObserver o) { if (!observers.contains(o)) observers.add(o); }
    public void removeObserver(PriceObserver o) { observers.remove(o); }
    public void notifyObservers(String dishName, double newPrice) { observers.forEach(o -> o.onPriceDrop(dishName, newPrice, this)); }

    public synchronized void changeDishPrice(String dishId, double newPrice, String owner) {
        Dish d = menu.get(dishId); if (d==null) return; double old = d.getPrice(); d.setPrice(newPrice);
        System.out.println("[INFO] " + name + " changed " + d.getBaseName() + " from " + old + " to " + newPrice);
        if (newPrice < old) { double pct = (old - newPrice) / old; if (pct > 0.15) notifyObservers(d.getBaseName(), newPrice); }
    }

    // respond to competitor price drop
    @Override
    public synchronized void onPriceDrop(String dishName, double sourcePrice, Restaurant source) {
        menu.values().stream().filter(d -> d.getBaseName().equalsIgnoreCase(dishName)).findFirst().ifPresent(d -> {
            double old = d.getPrice(); double reduction = old * 0.05; double np = Math.round((old - reduction) * 100.0)/100.0; d.setPrice(np);
            System.out.println("[PRICE WAR] " + name + " adjusted " + d.getBaseName() + " from " + old + " to " + np + " due to " + source.getName());
        });
    }

    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean b) { blocked = b; }
    public void addRevenue(double r) { totalRevenue += r; }
    public double getTotalRevenue() { return totalRevenue; }
    public void setDiscountStrategy(DiscountStrategy s) { discountStrategy = s; }
    public DiscountStrategy getDiscountStrategy() { return discountStrategy; }

    public void printMenu() { System.out.println("--- Menu: " + name + " ---"); menu.values().forEach(d -> System.out.printf("%s | ID:%s | Rs %.2f | Avg: %s\n", d.getBaseName(), d.getId(), d.getPrice(), d.getAverageRating().isPresent() ? String.format("%.2f", d.getAverageRating().getAsDouble()) : "N/A")); }
}

class NoDiscount implements DiscountStrategy {
    @Override public double applyDiscount(double amount, com.chefswar.orders.Order order) { return 0; }
}
