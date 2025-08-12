package src.main.java.com.chefswar.orders;

public class FlatDiscount implements DiscountStrategy {
    private double amount;
    public FlatDiscount(double amount) { this.amount = amount; }
    @Override public double applyDiscount(double subtotal, com.chefswar.orders.Order order) { return Math.min(amount, subtotal); }

    @Override
    public double applyDiscount(double subtotal, com.chefswar.orders.Order order) {
        return 0;
    }

    @Override
    public double applyDiscount(double subtotal, com.chefswar.orders.Order order) {
        return 0;
    }
}
