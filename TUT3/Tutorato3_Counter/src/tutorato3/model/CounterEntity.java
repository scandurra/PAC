package tutorato3.model;

public class CounterEntity {
    private final int id;
    private String name;
    private String owner;
    private int value;
    private CounterType type;

    public CounterEntity(int id, String name, String owner, CounterType type) {
        this.id = id;
        this.name = name;
        this.owner = owner;
        this.type = type;
        this.value = 0;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getOwner() { return owner; }

    public void setOwner(String owner) { this.owner = owner; }

    public int getValue() { return value; }

    public void setValue(int value) { this.value = value; }

    public CounterType getType() { return type; }

    public void setType(CounterType type) { this.type = type; }

    @Override
    public String toString() {
        return id + ":" + name + "=" + value + " (" + owner + ", " + type + ")";
    }
}
