package core.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class TrafficLight {
    private static final Logger logger = Logger.getLogger(TrafficLight.class.getName());
    
    private String id;
    private int currentPhase;
    private Map<Integer, Integer> phaseDurations;
    private List<TrafficLightPhase> phases;
    private double timeInPhase;
    
    public TrafficLight(String id) {
        this.id = id;
        this.phaseDurations = new HashMap<>();
        this.phases = new ArrayList<>();
        this.currentPhase = 0;
        this.timeInPhase = 0;
    }
    
    public void addPhase(TrafficLightPhase phase) {
        phases.add(phase);
        phaseDurations.put(phase.getIndex(), phase.getDuration());
        logger.fine("Added phase " + phase.getIndex() + " to TL " + id);
    }
    
    public void update(int phase, Map<Integer, Integer> durations) {
        if (this.currentPhase != phase) {
            logger.info("TL " + id + " changed from phase " + currentPhase + " to " + phase);
            this.timeInPhase = 0;
        }
        this.currentPhase = phase;
        this.phaseDurations = durations;
    }
    
    public void advanceTime(double deltaTime) {
        timeInPhase += deltaTime;
    }
    
    public TrafficLightPhase getCurrentPhaseObject() {
        if (currentPhase >= 0 && currentPhase < phases.size()) {
            return phases.get(currentPhase);
        }
        return null;
    }
    
    public double getRemainingTime() {
        Integer duration = phaseDurations.get(currentPhase);
        if (duration != null) {
            return Math.max(0, duration - timeInPhase);
        }
        return 0;
    }
    
    public boolean isGreen(int connectionIndex) {
        TrafficLightPhase phase = getCurrentPhaseObject();
        return phase != null && phase.isGreen(connectionIndex);
    }
    
    public String getId() { return id; }
    public int getCurrentPhase() { return currentPhase; }
    public void setCurrentPhase(int currentPhase) {
        this.currentPhase = currentPhase;
        this.timeInPhase = 0;
    }
    public Map<Integer, Integer> getPhaseDurations() { return phaseDurations; }
    public List<TrafficLightPhase> getPhases() { return new ArrayList<>(phases); }
    public double getTimeInPhase() { return timeInPhase; }
    
    @Override
    public String toString() {
        return "TrafficLight{id='" + id + "', phase=" + currentPhase + 
               ", timeInPhase=" + String.format("%.1f", timeInPhase) + "s}";
    }
}