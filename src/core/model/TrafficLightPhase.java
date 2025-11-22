package core.model;

public class TrafficLightPhase {
    private int index;
    private String state;
    private int duration;
    private String name;
    
    public TrafficLightPhase(int index, String state, int duration) {
        this.index = index;
        this.state = state;
        this.duration = duration;
        this.name = "Phase " + index;
    }
    
    public TrafficLightPhase(int index, String state, int duration, String name) {
        this.index = index;
        this.state = state;
        this.duration = duration;
        this.name = name;
    }
    
    public boolean isGreen(int signalIndex) {
        if (signalIndex >= 0 && signalIndex < state.length()) {
            char signal = state.charAt(signalIndex);
            return signal == 'G' || signal == 'g';
        }
        return false;
    }
    
    public boolean isRed(int signalIndex) {
        if (signalIndex >= 0 && signalIndex < state.length()) {
            char signal = state.charAt(signalIndex);
            return signal == 'r' || signal == 'R';
        }
        return false;
    }
    
    public boolean isYellow(int signalIndex) {
        if (signalIndex >= 0 && signalIndex < state.length()) {
            char signal = state.charAt(signalIndex);
            return signal == 'y' || signal == 'Y';
        }
        return false;
    }
    
    public int getIndex() { return index; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    @Override
    public String toString() {
        return "Phase{" + name + ", state='" + state + "', duration=" + duration + "s}";
    }
}