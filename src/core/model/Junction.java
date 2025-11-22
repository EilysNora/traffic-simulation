package core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Junction {
    private static final Logger logger = Logger.getLogger(Junction.class.getName());
    
    private String id;
    private double x;
    private double y;
    private JunctionType type;
    private List<String> incomingEdges;
    private List<String> outgoingEdges;
    private TrafficLight trafficLight;
    
    public enum JunctionType {
        PRIORITY,
        TRAFFIC_LIGHT,
        RIGHT_BEFORE_LEFT,
        DEAD_END
    }
    
    public Junction(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.type = JunctionType.PRIORITY;
        this.incomingEdges = new ArrayList<>();
        this.outgoingEdges = new ArrayList<>();
    }
    
    public Junction(String id, double x, double y, JunctionType type) {
        this(id, x, y);
        this.type = type;
    }
    
    public void addIncomingEdge(String edgeId) {
        if (!incomingEdges.contains(edgeId)) {
            incomingEdges.add(edgeId);
            logger.fine("Added incoming edge " + edgeId + " to junction " + id);
        }
    }
    
    public void addOutgoingEdge(String edgeId) {
        if (!outgoingEdges.contains(edgeId)) {
            outgoingEdges.add(edgeId);
            logger.fine("Added outgoing edge " + edgeId + " to junction " + id);
        }
    }
    
    public void setTrafficLight(TrafficLight tl) {
        this.trafficLight = tl;
        this.type = JunctionType.TRAFFIC_LIGHT;
        logger.fine("Traffic light " + tl.getId() + " assigned to junction " + id);
    }
    
    public boolean hasTrafficLight() {
        return trafficLight != null;
    }
    
    public double distanceTo(Junction other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    public JunctionType getType() { return type; }
    public void setType(JunctionType type) { this.type = type; }
    public List<String> getIncomingEdges() { return new ArrayList<>(incomingEdges); }
    public List<String> getOutgoingEdges() { return new ArrayList<>(outgoingEdges); }
    public TrafficLight getTrafficLight() { return trafficLight; }
    
    @Override
    public String toString() {
        return "Junction{id='" + id + "', pos=(" + x + "," + y + 
               "), type=" + type + ", hasTrafficLight=" + hasTrafficLight() + "}";
    }
}