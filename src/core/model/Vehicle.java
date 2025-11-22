package core.model;

import java.util.logging.Logger;

public class Vehicle {
    private static final Logger logger = Logger.getLogger(Vehicle.class.getName());
    
    private String id;
    private String edge;
    private String lane;
    private double speed;
    private double position;
    private double acceleration;
    private String color;
    private String routeId;
    private String vehicleType;
    private double departTime;
    private double angle;
    
    public Vehicle(String id) {
        this.id = id;
        this.vehicleType = "passenger";
        this.color = "255,255,0";
    }
    
    public Vehicle(String id, String vehicleType) {
        this.id = id;
        this.vehicleType = vehicleType;
        this.color = "255,255,0";
    }
    
    public void update(String edge, double speed, String color) {
        this.edge = edge;
        this.speed = speed;
        this.color = color;
        logger.fine("Updated vehicle " + id + " (edge=" + edge + ", speed=" + speed + ")");
    }
    
    public void updateFull(String edge, String lane, double speed, 
                          double position, double acceleration, double angle) {
        this.edge = edge;
        this.lane = lane;
        this.speed = speed;
        this.position = position;
        this.acceleration = acceleration;
        this.angle = angle;
        logger.fine("Full update for vehicle " + id);
    }
    
    public boolean isStopped() {
        return speed < 0.1;
    }
    
    public boolean isAccelerating() {
        return acceleration > 0.1;
    }
    
    public boolean isBraking() {
        return acceleration < -0.1;
    }
    
    public double timeToReach(double targetSpeed) {
        if (acceleration == 0) return Double.POSITIVE_INFINITY;
        return (targetSpeed - speed) / acceleration;
    }
    
    public String getId() { return id; }
    public String getEdge() { return edge; }
    public void setEdge(String edge) { this.edge = edge; }
    public String getLane() { return lane; }
    public void setLane(String lane) { this.lane = lane; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) {
        this.speed = speed;
        logger.fine("Speed set for " + id + " to " + speed);
    }
    public double getPosition() { return position; }
    public void setPosition(double position) { this.position = position; }
    public double getAcceleration() { return acceleration; }
    public void setAcceleration(double acceleration) { this.acceleration = acceleration; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public double getDepartTime() { return departTime; }
    public void setDepartTime(double departTime) { this.departTime = departTime; }
    public double getAngle() { return angle; }
    public void setAngle(double angle) { this.angle = angle; }
    
    @Override
    public String toString() {
        return "Vehicle{id='" + id + "', edge='" + edge + 
               "', speed=" + String.format("%.2f", speed) + " m/s, pos=" + 
               String.format("%.2f", position) + "m}";
    }
}