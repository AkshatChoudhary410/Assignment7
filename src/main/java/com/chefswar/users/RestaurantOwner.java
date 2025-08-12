package src.main.java.com.chefswar.users;

import com.chefswar.restaurants.Restaurant;

public class RestaurantOwner extends com.chefswar.users.User {
    private final Restaurant restaurant;
    public RestaurantOwner(int id, String name, Restaurant restaurant) { super(id, name); this.restaurant = restaurant; }
    public Restaurant getRestaurant() { return restaurant; }
}
