package src.main.java.com.chefswar.dishes;

public class DishDecorator extends Dish {
    protected Dish wrappee;
    protected String addonLabel;
    protected double addonPrice;

    public DishDecorator(String id, Dish wrappee, String addonLabel, double addonPrice) {
        super(id, wrappee.getBaseName(), wrappee.getPrice() + addonPrice);
        this.wrappee = wrappee; this.addonLabel = addonLabel; this.addonPrice = addonPrice;
    }

    @Override public String getDisplayName() { return wrappee.getBaseName() + " + " + addonLabel; }
}
