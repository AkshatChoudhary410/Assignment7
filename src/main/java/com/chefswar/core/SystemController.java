package src.main.java.com.chefswar.core;

import com.chefswar.dishes.BaseDish;
import src.main.java.com.chefswar.users.*;
import src.main.java.com.chefswar.restaurants.Restaurant;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class SystemController {
    private Scanner sc = new Scanner(System.in);
    private Map<Integer, User> users = new HashMap<>();
    private Map<String, Restaurant> restaurants = new LinkedHashMap<>();
    private Map<String, com.chefswar.dishes.Dish> allDishes = new HashMap<>();
    private List<com.chefswar.orders.Order> orders = new ArrayList<>();

    private AtomicInteger userSeq = new AtomicInteger(1000);
    private AtomicInteger dishSeq = new AtomicInteger(1);
    private AtomicInteger restSeq = new AtomicInteger(1);
    private AtomicInteger orderSeq = new AtomicInteger(1);

    public void seedDemoData() {
        Restaurant r1 = new Restaurant("R" + restSeq.getAndIncrement(), "Bistro Palace");
        Restaurant r2 = new Restaurant("R" + restSeq.getAndIncrement(), "Spice Hub");
        Restaurant r3 = new Restaurant("R" + restSeq.getAndIncrement(), "Green Leaf");
        restaurants.put(r1.getId(), r1);
        restaurants.put(r2.getId(), r2);
        restaurants.put(r3.getId(), r3);

        // register mutual observers
        restaurants.values().forEach(a -> restaurants.values().forEach(b -> { if (!a.getId().equals(b.getId())) a.registerObserver(b); }));

        addSampleDishes(r1, Arrays.asList(new DishSpec("Burger",199), new DishSpec("Fries",79), new DishSpec("Pasta",249), new DishSpec("Caesar Salad",179), new DishSpec("Coffee",99), new DishSpec("Brownie",129)));
        addSampleDishes(r2, Arrays.asList(new DishSpec("Chicken Biryani",299), new DishSpec("Mutton Biryani",399), new DishSpec("Paneer Butter Masala",249), new DishSpec("Naan",29), new DishSpec("Raita",49)));
        addSampleDishes(r3, Arrays.asList(new DishSpec("Veg Wrap",149), new DishSpec("Hummus",99), new DishSpec("Falafel",129), new DishSpec("Quinoa Salad",199), new DishSpec("Green Juice",119)));

        Customer c1 = new Customer(userSeq.getAndIncrement(), "Alice");
        Customer c2 = new Customer(userSeq.getAndIncrement(), "Bob");
        users.put(c1.getId(), c1); users.put(c2.getId(), c2);

        RestaurantOwner o1 = new RestaurantOwner(userSeq.getAndIncrement(), "Ravi", r1);
        RestaurantOwner o2 = new RestaurantOwner(userSeq.getAndIncrement(), "Sana", r2);
        users.put(o1.getId(), o1); users.put(o2.getId(), o2);

        SystemAdmin admin = new SystemAdmin(userSeq.getAndIncrement(), "Admin");
        users.put(admin.getId(), admin);

        System.out.println("[SEED] Demo data created. Use it to explore the system.");
    }

    private void addSampleDishes(Restaurant r, List<DishSpec> specs) {
        specs.forEach(s -> {
            String id = "D" + dishSeq.getAndIncrement();
            BaseDish bd = new BaseDish(id, s.name, s.price);
            r.addDish(bd);
            allDishes.put(bd.getId(), bd);
        });
    }

    public void run() {
        System.out.println("Welcome to Chef's War - Console Edition");
        boolean exit = false;
        while (!exit) {
            try {
                System.out.println("\nChoose role:\n1) Customer 2) Restaurant Owner 3) System Admin 4) Exit");
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: customerFlow(); break;
                    case 2: ownerFlow(); break;
                    case 3: adminFlow(); break;
                    case 4: exit = true; break;
                    default: System.out.println("Invalid");
                }
            } catch (Exception e) { System.out.println("Invalid input, try again."); }
        }
        System.out.println("Goodbye!");
    }

    // --- Customer flow (trimmed for brevity here; full methods are implemented below) ---
    private void customerFlow() {
        System.out.println("Enter customer user id (or 0 to register new): ");
        int id = Integer.parseInt(sc.nextLine());
        Customer c = null;
        if (id == 0) {
            System.out.println("Enter your name: ");
            String name = sc.nextLine();
            c = new Customer(userSeq.getAndIncrement(), name);
            users.put(c.getId(), c);
            System.out.println("Registered. Your id: " + c.getId());
        } else {
            User u = users.get(id);
            if (!(u instanceof Customer)) { System.out.println("No such customer id"); return; }
            c = (Customer) u;
        }
        boolean back = false;
        while (!back) {
            System.out.println("\nCustomer Menu:\n1) Browse Restaurants 2) View Order History 3) Back");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1: browseAndOrder(c); break;
                case 2: viewOrderHistory(c); break;
                case 3: back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void browseAndOrder(Customer c) {
        System.out.println("Available Restaurants:");
        restaurants.values().stream().filter(r -> !r.isBlocked()).forEach(r -> System.out.println(r.getId() + ": " + r.getName()));
        System.out.println("Enter restaurant ID to view menu or 'back':");
        String rid = sc.nextLine();
        if (rid.equalsIgnoreCase("back")) return;
        Restaurant rest = restaurants.get(rid);
        if (rest == null) { System.out.println("No such restaurant"); return; }
        if (rest.isBlocked()) { System.out.println("This restaurant is currently blocked"); return; }
        boolean done = false;
        Order order = new Order("O" + orderSeq.getAndIncrement(), c, rest);
        while (!done) {
            rest.printMenu();
            System.out.println("Choose dish by ID to add to cart, 'done' to finish, 'back' to cancel:");
            String in = sc.nextLine();
            if (in.equalsIgnoreCase("done")) {
                if (order.getItems().isEmpty()) { System.out.println("No items in order"); return; }
                synchronized (this) {
                    orders.add(order);
                    rest.addRevenue(order.getTotal());
                    c.addOrder(order);
                }
                order.printBill();
                System.out.println("Order placed. Please rate dishes? (y/n)");
                String r = sc.nextLine();
                if (r.equalsIgnoreCase("y")) rateDishes(order);
                done = true;
            } else if (in.equalsIgnoreCase("back")) { System.out.println("Cancelled"); return; }
            else {
                Optional<Dish> maybe = rest.findDishById(in);
                if (!maybe.isPresent()) { System.out.println("No such dish id"); continue; }
                Dish dish = maybe.get();
                Dish current = dish;
                System.out.println("Customize? (y/n)");
                String cu = sc.nextLine();
                if (cu.equalsIgnoreCase("y")) {
                    boolean adding = true;
                    DishBuilder db = new DishBuilder(current);
                    while (adding) {
                        System.out.println("Enter addon name (or 'done') and price separated by comma (e.g. Extra Cheese,20)");
                        String line = sc.nextLine();
                        if (line.equalsIgnoreCase("done")) { adding = false; break; }
                        String[] parts = line.split(",");
                        if (parts.length < 2) { System.out.println("Invalid format"); continue; }
                        String an = parts[0].trim(); double ap = Double.parseDouble(parts[1].trim());
                        db.addAddon(an, ap);
                        System.out.println("Add another? (y/n)");
                        String more = sc.nextLine(); if (!more.equalsIgnoreCase("y")) adding = false;
                    }
                    current = db.build();
                }
                order.addItem(current);
                System.out.println("Added: " + current.getName() + " Rs " + current.getPrice());
            }
        }
    }

    private void rateDishes(Order order) {
        for (Dish d : order.getItems()) {
            String baseId = findBaseDishId(d);
            Dish base = allDishes.get(baseId);
            if (base == null) continue;
            System.out.println("Rate dish " + base.getName() + " (1-5):");
            int r = Integer.parseInt(sc.nextLine());
            if (r < 1 || r > 5) { System.out.println("Invalid rating"); continue; }
            base.addRating(r);
            System.out.println("Thanks for rating!");
        }
    }

    private String findBaseDishId(Dish d) {
        Optional<Map.Entry<String, Dish>> maybe = allDishes.entrySet().stream().filter(e -> e.getValue().getName().equalsIgnoreCase(d.getBaseName())).findFirst();
        return maybe.map(Map.Entry::getKey).orElseGet(() -> d.getId());
    }

    private void viewOrderHistory(Customer c) {
        List<Order> hist = c.getOrderHistory();
        if (hist.isEmpty()) { System.out.println("No orders yet."); return; }
        hist.forEach(o -> System.out.printf("%s | %s | Items: %d | Total: Rs %.2f\n", o.getId(), o.getStatus(), o.getItems().size(), o.getTotal()));
    }

    // --- Owner flow ---
    private void ownerFlow() {
        System.out.println("Enter your owner user id (or 0 to register new owner): ");
        int id = Integer.parseInt(sc.nextLine());
        RestaurantOwner owner = null;
        if (id == 0) {
            System.out.println("Enter name:");
            String name = sc.nextLine();
            System.out.println("Choose restaurant name:");
            String rname = sc.nextLine();
            Restaurant r = new Restaurant("R" + restSeq.getAndIncrement(), rname);
            restaurants.put(r.getId(), r);
            restaurants.values().forEach(other -> { if (!other.getId().equals(r.getId())) { r.registerObserver(other); other.registerObserver(r); } });
            owner = new RestaurantOwner(userSeq.getAndIncrement(), name, r);
            users.put(owner.getId(), owner);
            System.out.println("Registered owner. Your id: " + owner.getId());
        } else {
            User u = users.get(id);
            if (!(u instanceof RestaurantOwner)) { System.out.println("No such owner id"); return; }
            owner = (RestaurantOwner) u;
        }
        Restaurant r = owner.getRestaurant();
        boolean back = false;
        while (!back) {
            System.out.println("\nOwner Menu for " + r.getName() + ":\n1) Add Dish 2) Remove Dish 3) Change Price 4) Set Offer/Discount 5) View Competitors' Prices 6) View Menu 7) Back");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1: addDishByOwner(r); break;
                case 2: removeDishByOwner(r); break;
                case 3: changePriceByOwner(r, owner.getName()); break;
                case 4: setOfferForRestaurant(r); break;
                case 5: viewCompetitorPrices(r); break;
                case 6: r.printMenu(); break;
                case 7: back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void addDishByOwner(Restaurant r) {
        System.out.println("Enter dish name:");
        String name = sc.nextLine();
        System.out.println("Enter price:");
        double price = Double.parseDouble(sc.nextLine());
        String id = "D" + dishSeq.getAndIncrement();
        BaseDish bd = new BaseDish(id, name, price);
        r.addDish(bd);
        allDishes.put(bd.getId(), bd);
        System.out.println("Dish added with id " + bd.getId());
    }

    private void removeDishByOwner(Restaurant r) {
        System.out.println("Enter dish id to remove:");
        String id = sc.nextLine();
        r.removeDish(id);
        allDishes.remove(id);
        System.out.println("Removed if existed. Menu size now: " + r.getMenu().size());
    }

    private void changePriceByOwner(Restaurant r, String ownerName) {
        System.out.println("Enter dish id to change price:");
        String id = sc.nextLine();
        Optional<Dish> maybe = r.findDishById(id);
        if (!maybe.isPresent()) { System.out.println("No such dish"); return; }
        Dish d = maybe.get();
        System.out.println("Current: " + d.getPrice() + ". Enter new price:");
        double np = Double.parseDouble(sc.nextLine());
        r.changeDishPrice(id, np, ownerName);
    }

    private void setOfferForRestaurant(Restaurant r) {
        System.out.println("Choose offer type:\n1) No Offer 2) Percentage off 3) Flat off");
        int t = Integer.parseInt(sc.nextLine());
        switch (t) {
            case 1: r.setDiscountStrategy(new NoDiscount()); break;
            case 2: System.out.println("Enter percent (e.g. 0.1 for 10%):"); double p = Double.parseDouble(sc.nextLine()); r.setDiscountStrategy(new PercentageDiscount(p)); break;
            case 3: System.out.println("Enter flat rupee off:"); double a = Double.parseDouble(sc.nextLine()); r.setDiscountStrategy(new FlatDiscount(a)); break;
            default: System.out.println("Invalid");
        }
        System.out.println("Offer set.");
    }

    private void viewCompetitorPrices(Restaurant r) {
        System.out.println("Enter dish name to compare:");
        String name = sc.nextLine();
        restaurants.values().forEach(other -> {
            other.findDishByName(name).ifPresent(d -> System.out.printf("%s -> Rs %.2f\n", other.getName(), d.getPrice()));
        });
    }

    // --- Admin flow ---
    private void adminFlow() {
        System.out.println("Enter admin user id:");
        int id = Integer.parseInt(sc.nextLine());
        User u = users.get(id);
        if (!(u instanceof SystemAdmin)) { System.out.println("No such admin id"); return; }
        boolean back = false;
        while (!back) {
            System.out.println("\nAdmin Menu:\n1) Block/Unblock Restaurant 2) View Analytics 3) View Top 3 Dishes 4) Back");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1: blockUnblock(); break;
                case 2: viewAnalytics(); break;
                case 3: viewTop3Dishes(); break;
                case 4: back = true; break;
                default: System.out.println("Invalid");
            }
        }
    }

    private void blockUnblock() {
        System.out.println("Restaurants:");
        restaurants.values().forEach(r -> System.out.println(r.getId() + ": " + r.getName() + " | Blocked: " + r.isBlocked()));
        System.out.println("Enter restaurant id to toggle block/unblock:");
        String id = sc.nextLine();
        Restaurant r = restaurants.get(id);
        if (r == null) { System.out.println("No such restaurant"); return; }
        r.setBlocked(!r.isBlocked());
        System.out.println("Toggled. Now blocked = " + r.isBlocked());
    }

    private void viewAnalytics() {
        System.out.println("--- Analytics ---");
        restaurants.values().stream().forEach(r -> System.out.printf("%s -> Total Revenue: Rs %.2f\n", r.getName(), r.getTotalRevenue()));
        Map<String, Long> dishCount = orders.stream().flatMap(o -> o.getItems().stream()).collect(Collectors.groupingBy(d -> findBaseDishId(d), Collectors.counting()));
        Optional<Map.Entry<String, Long>> most = dishCount.entrySet().stream().max(Map.Entry.comparingByValue());
        if (most.isPresent()) {
            String dishId = most.get().getKey(); long cnt = most.get().getValue();
            Dish d = allDishes.get(dishId);
            if (d != null) System.out.println("Most ordered dish overall: " + d.getName() + " (" + cnt + " orders)");
        } else System.out.println("No orders yet.");
        Optional<Dish> topRated = allDishes.values().stream().filter(d -> d.getAverageRating().isPresent())
                .max(Comparator.comparingDouble(d -> d.getAverageRating().getAsDouble()));
        if (topRated.isPresent()) System.out.println("Dish with highest avg rating: " + topRated.get().getName() + " (" + topRated.get().getAverageRating().getAsDouble() + ")");
        else System.out.println("No rated dishes yet.");
    }

    private void viewTop3Dishes() {
        Map<String, Long> dishCount = orders.stream().flatMap(o -> o.getItems().stream()).collect(Collectors.groupingBy(d -> findBaseDishId(d), Collectors.counting()));
        List<Map.Entry<String, Long>> top3 = dishCount.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(3).collect(Collectors.toList());
        System.out.println("Top 3 most ordered dishes overall:");
        for (Map.Entry<String, Long> e : top3) {
            Dish d = allDishes.get(e.getKey());
            if (d != null) System.out.println(d.getName() + " -> " + e.getValue());
        }
    }
}

class DishSpec { String name; double price; DishSpec(String n, double p) { name=n; price=p; } }
