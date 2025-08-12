package com.chefswar.dishes;

import java.util.concurrent.atomic.AtomicInteger;

public class DishBuilder {
    private Dish base;
    private static AtomicInteger seq = new AtomicInteger(0);
    public DishBuilder(Dish base) { this.base = base; }
    public DishBuilder addAddon(String label, double price) { String id = base.getId() + "-A" + seq.incrementAndGet(); base = new DishDecorator(id, base, label, price); return this; }
    public Dish build() { return base; }
}
