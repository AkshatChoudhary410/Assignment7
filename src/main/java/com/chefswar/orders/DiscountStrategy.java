package src.main.java.com.chefswar.orders;

public interface DiscountStrategy {
    double applyDiscount(double subtotal, Order order);
}
