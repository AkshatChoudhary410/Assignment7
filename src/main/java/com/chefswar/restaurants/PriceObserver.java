package src.main.java.com.chefswar.restaurants;

public interface PriceObserver {
    void onPriceDrop(String dishName, double sourcePrice, com.chefswar.restaurants.Restaurant source);
}
