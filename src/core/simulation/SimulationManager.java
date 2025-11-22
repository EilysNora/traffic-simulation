package core.simulation;

import core.model.*;
import it.polito.appeal.traci.SumoTraciConnection;
import de.tudresden.sumo.cmd.Simulation;
import de.tudresden.sumo.cmd.Vehicle;
import de.tudresden.sumo.cmd.Edge;
import de.tudresden.sumo.cmd.Trafficlight;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Manages the simulation lifecycle and synchronizes between SUMO and Java model
 */
public class SimulationManager {
    private static final Logger logger = Logger.getLogger(SimulationManager.class.getName());
    
    private SumoTraciConnection connection;
    private Map<String, core.model.Vehicle> vehicles;
    private Map<String, Road> roads;
    private Map<String, Junction> junctions;
    private Map<String, TrafficLight> trafficLights;
    private double simulationTime;
    private boolean isRunning;
    private int stepCount;
    
    public SimulationManager() {
        this.vehicles = new HashMap<>();
        this.roads = new HashMap<>();
        this.junctions = new HashMap<>();
        this.trafficLights = new HashMap<>();
        this.simulationTime = 0.0;
        this.isRunning = false;
        this.stepCount = 0;
    }
    
    /**
     * Initialize connection to SUMO
     */
    public void initialize(int port) throws Exception {
        logger.info("Initializing connection to SUMO on port " + port);
        connection = new SumoTraciConnection(port);
        connection.runServer();
        isRunning = true;
        logger.info("Successfully connected to SUMO");
    }
    
    /**
     * Initialize the network structure (roads, junctions)
     */
    public void initializeNetwork() {
        // Create junctions
        Junction j1 = new Junction("gneJ0", -200.0, 100.0, Junction.JunctionType.DEAD_END);
        Junction j2 = new Junction("gneJ1", 100.0, 100.0, Junction.JunctionType.TRAFFIC_LIGHT);
        Junction j3 = new Junction("gneJ4", 100.0, -100.0, Junction.JunctionType.DEAD_END);
        
        junctions.put("gneJ0", j1);
        junctions.put("gneJ1", j2);
        junctions.put("gneJ4", j3);
        
        // Create roads
        Road r1 = new Road("gneE0", "gneJ0", "gneJ1", 296.80, 13.89, 1);
        Road r2 = new Road("-gneE0", "gneJ1", "gneJ0", 296.80, 13.89, 1);
        Road r3 = new Road("gneE2", "gneJ1", "gneJ4", 196.80, 13.89, 1);
        Road r4 = new Road("-gneE2", "gneJ4", "gneJ1", 196.80, 13.89, 1);
        
        roads.put("gneE0", r1);
        roads.put("-gneE0", r2);
        roads.put("gneE2", r3);
        roads.put("-gneE2", r4);
        
        // Setup junction connections
        j1.addOutgoingEdge("gneE0");
        j1.addIncomingEdge("-gneE0");
        j2.addIncomingEdge("gneE0");
        j2.addOutgoingEdge("-gneE0");
        j2.addOutgoingEdge("gneE2");
        j2.addIncomingEdge("-gneE2");
        j3.addIncomingEdge("gneE2");
        j3.addOutgoingEdge("-gneE2");
        
        // Create traffic light
        TrafficLight tl = new TrafficLight("gneJ1");
        tl.addPhase(new TrafficLightPhase(0, "GGrr", 30, "Main Green"));
        tl.addPhase(new TrafficLightPhase(1, "yyrr", 3, "Main Yellow"));
        tl.addPhase(new TrafficLightPhase(2, "rrGG", 25, "Cross Green"));
        tl.addPhase(new TrafficLightPhase(3, "rryy", 3, "Cross Yellow"));
        
        trafficLights.put("gneJ1", tl);
        j2.setTrafficLight(tl);
        
        logger.info("Network initialized: " + junctions.size() + " junctions, " + 
                    roads.size() + " roads, " + trafficLights.size() + " traffic lights");
    }
    
    /**
     * Execute one simulation step
     */
    public void step() throws Exception {
        if (!isRunning) {
            throw new IllegalStateException("Simulation not running");
        }
        
        // Advance SUMO simulation
        connection.do_timestep();
        stepCount++;
        
        // Update simulation time
        simulationTime = (double) connection.do_job_get(Simulation.getTime());
        
        // Update vehicles
        updateVehicles();
        
        // Update traffic lights
        updateTrafficLights();
        
        logger.fine("Step " + stepCount + " completed. Time: " + simulationTime + "s");
    }
    
    /**
     * Update all vehicles from SUMO
     */
    private void updateVehicles() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> vehicleIds = (List<String>) connection.do_job_get(Vehicle.getIDList());
        
        // Remove vehicles that are no longer in simulation
        vehicles.keySet().retainAll(vehicleIds);
        
        // Update or create vehicles
        for (String vehId : vehicleIds) {
            core.model.Vehicle vehicle = vehicles.get(vehId);
            
            if (vehicle == null) {
                vehicle = new core.model.Vehicle(vehId);
                vehicles.put(vehId, vehicle);
                logger.info("New vehicle entered: " + vehId);
            }
            
            // Get vehicle data from SUMO
            String edgeId = (String) connection.do_job_get(Vehicle.getRoadID(vehId));
            String laneId = (String) connection.do_job_get(Vehicle.getLaneID(vehId));
            double speed = (double) connection.do_job_get(Vehicle.getSpeed(vehId));
            double position = (double) connection.do_job_get(Vehicle.getLanePosition(vehId));
            double angle = (double) connection.do_job_get(Vehicle.getAngle(vehId));
            
            // Update vehicle object
            vehicle.updateFull(edgeId, laneId, speed, position, 0.0, angle);
            
            // Update road associations
            updateVehicleRoadAssociation(vehicle, edgeId);
        }
        
        logger.fine("Updated " + vehicles.size() + " vehicles");
    }
    
    /**
     * Update vehicle-road associations
     */
    private void updateVehicleRoadAssociation(core.model.Vehicle vehicle, String newEdgeId) {
        // Remove vehicle from old road
        for (Road road : roads.values()) {
            road.removeVehicle(vehicle);
        }
        
        // Add vehicle to new road
        Road currentRoad = roads.get(newEdgeId);
        if (currentRoad != null) {
            currentRoad.addVehicle(vehicle);
        }
    }
    
    /**
     * Update all traffic lights from SUMO
     */
    private void updateTrafficLights() throws Exception {
        for (Map.Entry<String, TrafficLight> entry : trafficLights.entrySet()) {
            String tlId = entry.getKey();
            TrafficLight tl = entry.getValue();
            
            try {
                // Get current phase from SUMO
                int phase = (int) connection.do_job_get(Trafficlight.getPhase(tlId));
                
                // Get phase duration
                int duration = (int) connection.do_job_get(Trafficlight.getPhaseDuration(tlId));
                
                // Update traffic light
                Map<Integer, Integer> durations = new HashMap<>();
                durations.put(phase, duration);
                tl.update(phase, durations);
                tl.advanceTime(1.0);
                
            } catch (Exception e) {
                logger.warning("Failed to update traffic light " + tlId + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Get current simulation statistics
     */
    public String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Simulation Statistics ===\n");
        sb.append("Time: ").append(String.format("%.2f", simulationTime)).append("s\n");
        sb.append("Steps: ").append(stepCount).append("\n");
        sb.append("Vehicles: ").append(vehicles.size()).append("\n");
        sb.append("Roads: ").append(roads.size()).append("\n");
        sb.append("Junctions: ").append(junctions.size()).append("\n");
        sb.append("Traffic Lights: ").append(trafficLights.size()).append("\n");
        
        // Road statistics
        sb.append("\n--- Road Statistics ---\n");
        for (Road road : roads.values()) {
            if (road.getVehicles().size() > 0) {
                sb.append(road.getId()).append(": ")
                  .append(road.getVehicles().size()).append(" vehicles, ")
                  .append(String.format("%.2f", road.getAverageSpeed())).append(" m/s avg\n");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Close the connection and cleanup
     */
    public void close() {
        try {
            if (connection != null) {
                connection.close();
                logger.info("Connection closed");
            }
        } catch (Exception e) {
            logger.warning("Error closing connection: " + e.getMessage());
        }
        isRunning = false;
    }
    
    // Getters
    public core.model.Vehicle getVehicle(String id) { return vehicles.get(id); }
    public Road getRoad(String id) { return roads.get(id); }
    public Junction getJunction(String id) { return junctions.get(id); }
    public TrafficLight getTrafficLight(String id) { return trafficLights.get(id); }
    public Map<String, core.model.Vehicle> getAllVehicles() { return new HashMap<>(vehicles); }
    public Map<String, Road> getAllRoads() { return new HashMap<>(roads); }
    public Map<String, Junction> getAllJunctions() { return new HashMap<>(junctions); }
    public Map<String, TrafficLight> getAllTrafficLights() { return new HashMap<>(trafficLights); }
    public double getSimulationTime() { return simulationTime; }
    public int getStepCount() { return stepCount; }
    public boolean isRunning() { return isRunning; }
}