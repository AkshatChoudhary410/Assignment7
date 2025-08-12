package src.main.java.com.chefswar.orders;

public class NoDiscount implements DiscountStrategy {
    @Override public double applyDiscount(double subtotal, com.chefswar.orders.Order order) { return 0; }
}
