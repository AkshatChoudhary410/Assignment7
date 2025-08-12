package com.chefswar.dishes;

public class BaseDish extends com.chefswar.dishes.Dish {
    public BaseDish(String id, String name, double price) { super(id, name, price); }
    @Override public String getDisplayName() { return baseName; }
}
