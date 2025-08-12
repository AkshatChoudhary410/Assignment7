package src.main.java.com.chefswar.orders;

public class PercentageDiscount implements DiscountStrategy {
    private double pct; // 0.10 -> 10%
    public PercentageDiscount(double pct) { this.pct = pct; }
    @Override public double applyDiscount(double subtotal, Order order) { return subtotal * pct; }
}
