package src.main.java.com.chefswar.users;

public abstract class User {
    protected final int id;
    protected String name;
    public User(int id, String name) { this.id = id; this.name = name; }
    public int getId() { return id; }
    public String getName() { return name; }
}
