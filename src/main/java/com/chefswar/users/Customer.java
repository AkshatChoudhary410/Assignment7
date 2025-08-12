package src.main.java.com.chefswar.users;

import com.chefswar.orders.Order;
import java.util.*;

public class Customer extends com.chefswar.users.User {
    private List<Order> orderHistory = new ArrayList<>();
    public Customer(int id, String name) { super(id, name); }
    public void addOrder(Order o) { orderHistory.add(o); }
    public List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }
}
