package core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Road {
    private static final Logger logger = Logger.getLogger(Road.class.getName());
    
    private String id;
    private String fromJunction;
    private String toJunction;
    private double length;
    private double speedLimit;
    private int laneCount;
    private List<Vehicle> vehiclesOnRoad;
    
    public Road(String id, String fromJunction, String toJunction) {
        this.id = id;
        this.fromJunction = fromJunction;
        this.toJunction = toJunction;
        this.vehiclesOnRoad = new ArrayList<>();
        this.speedLimit = 13.89;
        this.laneCount = 1;
    }
    
    public Road(String id, String fromJunction, String toJunction, 
                double length, double speedLimit, int laneCount) {
        this.id = id;
        this.fromJunction = fromJunction;
        this.toJunction = toJunction;
        this.length = length;
        this.speedLimit = speedLimit;
        this.laneCount = laneCount;
        this.vehiclesOnRoad = new ArrayList<>();
    }
    
    public void addVehicle(Vehicle vehicle) {
        if (!vehiclesOnRoad.contains(vehicle)) {
            vehiclesOnRoad.add(vehicle);
            logger.fine("Vehicle " + vehicle.getId() + " added to road " + id);
        }
    }
    
    public void removeVehicle(Vehicle vehicle) {
        if (vehiclesOnRoad.remove(vehicle)) {
            logger.fine("Vehicle " + vehicle.getId() + " removed from road " + id);
        }
    }
    
    public double getOccupancy() {
        if (length == 0) return 0.0;
        double vehicleSpace = vehiclesOnRoad.size() * 5.0;
        return Math.min(1.0, vehicleSpace / length);
    }
    
    public double getAverageSpeed() {
        if (vehiclesOnRoad.isEmpty()) return speedLimit;
        
        double totalSpeed = 0;
        for (Vehicle v : vehiclesOnRoad) {
            totalSpeed += v.getSpeed();
        }
        return totalSpeed / vehiclesOnRoad.size();
    }
    
    public String getId() { return id; }
    public String getFromJunction() { return fromJunction; }
    public String getToJunction() { return toJunction; }
    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
    public double getSpeedLimit() { return speedLimit; }
    public void setSpeedLimit(double speedLimit) { this.speedLimit = speedLimit; }
    public int getLaneCount() { return laneCount; }
    public void setLaneCount(int laneCount) { this.laneCount = laneCount; }
    public List<Vehicle> getVehicles() { return new ArrayList<>(vehiclesOnRoad); }
    
    @Override
    public String toString() {
        return "Road{id='" + id + "', from='" + fromJunction + 
               "', to='" + toJunction + "', vehicles=" + vehiclesOnRoad.size() + "}";
    }
}