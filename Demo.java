import java.util.*;


abstract class Person {
    private final UUID id = UUID.randomUUID();
    private final String name;

    protected Person(String name) { this.name = name; }

    public String getName() { return name; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person person = (Person) o;
        return id.equals(person.id);
    }
    @Override public int hashCode() { return id.hashCode(); }

    @Override public String toString() { return getClass().getSimpleName() + "(" + name + ")"; }
}

final class Passenger extends Person { public Passenger(String name) { super(name); } }
final class Firefighter extends Person { public Firefighter(String name) { super(name); } }
final class PoliceOfficer extends Person { public PoliceOfficer(String name) { super(name); } }


class NoSeatAvailableException extends RuntimeException {
    public NoSeatAvailableException(String msg) { super(msg); }
}

class PassengerNotFoundException extends RuntimeException {
    public PassengerNotFoundException(String msg) { super(msg); }
}


abstract class Transport<T extends Person> {
    private final int capacity;
    private final List<T> seated = new ArrayList<>();

    protected Transport(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
    }

    public int getMaxSeats() { return capacity; }
    public int getOccupiedSeats() { return seated.size(); }
    public boolean isOnBoard(T p) { return seated.contains(p); }
    public List<T> getPassengersView() { return Collections.unmodifiableList(seated); }

    //посадка 
    public void board(T passenger) {
        Objects.requireNonNull(passenger, "passenger");
        if (getOccupiedSeats() >= capacity) {
            throw new NoSeatAvailableException(getClass().getSimpleName() + ": no free seats for " + passenger);
        }
        seated.add(passenger);
    }

    //висадка 
    public void disembark(T passenger) {
        Objects.requireNonNull(passenger, "passenger");
        if (!seated.remove(passenger)) {
            throw new PassengerNotFoundException(getClass().getSimpleName() + ": " + passenger + " is not on board");
        }
    }

    @Override public String toString() {
        return getClass().getSimpleName() + " " + getOccupiedSeats() + "/" + capacity + " " + seated;
    }
}


abstract class Automobile<T extends Person> extends Transport<T> {
    protected Automobile(int capacity) { super(capacity); }
}

class Bus extends Transport<Person> {              
    public Bus(int capacity) { super(capacity); }
}

class Taxi extends Automobile<Person> {           
    public Taxi(int capacity) { super(capacity); }
}

class PoliceCar extends Automobile<PoliceOfficer> {
    public PoliceCar(int capacity) { super(capacity); }
}

class FireTruck extends Automobile<Firefighter> {   
    public FireTruck(int capacity) { super(capacity); }
}


class Road {
    private final List<Automobile<?>> carsInRoad = new ArrayList<>();

    public void addCarToRoad(Automobile<?> car) {
        carsInRoad.add(Objects.requireNonNull(car, "car"));
    }

    public void addAllCarsToRoad(Collection<? extends Automobile<?>> cars) {
        Objects.requireNonNull(cars, "cars");
        for (Automobile<?> car : cars) addCarToRoad(car);
    }

    public List<Automobile<?>> getCarsView() {
        return Collections.unmodifiableList(carsInRoad);
    }

    public int getCountOfHumans() {
        int sum = 0;
        for (Automobile<?> car : carsInRoad) {
            sum += car.getOccupiedSeats();
        }
        return sum;
    }
}

public class Demo {
    public static void main(String[] args) {
        Bus bus = new Bus(3);
        Taxi taxi = new Taxi(2);
        PoliceCar policeCar = new PoliceCar(2);
        FireTruck fireTruck = new FireTruck(1);

        Passenger p1 = new Passenger("pasanger1");
        Passenger p2 = new Passenger("pasanger2");
        Firefighter f1 = new Firefighter("firefighter1");
        PoliceOfficer o1 = new PoliceOfficer("policeofficer1");

        bus.board(p1);
        bus.board(f1);
        bus.board(o1);
        System.out.println(bus); 

        taxi.board(p1);
        taxi.board(o1);
        System.out.println(taxi); 

        policeCar.board(o1);
        System.out.println(policeCar); 

        fireTruck.board(f1);
        System.out.println(fireTruck); 

        // приклади винятків
        try {
            bus.board(new Passenger("Extra"));    
        } catch (NoSeatAvailableException e) {
            System.out.println(e.getMessage());
        }

        try {
            taxi.disembark(new Passenger("Someone else")); 
        } catch (PassengerNotFoundException e) {
            System.out.println(e.getMessage());
        }
        Road road = new Road();
        road.addCarToRoad(taxi);
        road.addCarToRoad(policeCar);
        road.addCarToRoad(fireTruck);
        System.out.println("People in the cars on the road: " + road.getCountOfHumans()); 
    }
}
