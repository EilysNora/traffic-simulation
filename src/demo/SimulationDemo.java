package demo;

import core.model.*;
import java.util.HashMap;
import java.util.Map;

public class SimulationDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Traffic Simulation Model Demo ===\n");
        
        System.out.println("1. Creating Junctions...");
        Junction junction1 = new Junction("J1", -200.0, 100.0, Junction.JunctionType.DEAD_END);
        Junction junction2 = new Junction("J2", 100.0, 100.0, Junction.JunctionType.TRAFFIC_LIGHT);
        Junction junction3 = new Junction("J3", 100.0, -100.0, Junction.JunctionType.DEAD_END);
        
        System.out.println("   " + junction1);
        System.out.println("   " + junction2);
        System.out.println("   " + junction3);
        System.out.println();
        
        System.out.println("2. Creating Roads...");
        Road road1 = new Road("gneE0", "J1", "J2", 296.80, 13.89, 1);
        Road road2 = new Road("-gneE0", "J2", "J1", 296.80, 13.89, 1);
        Road road3 = new Road("gneE2", "J2", "J3", 196.80, 13.89, 1);
        Road road4 = new Road("-gneE2", "J3", "J2", 196.80, 13.89, 1);
        
        junction1.addOutgoingEdge("gneE0");
        junction1.addIncomingEdge("-gneE0");
        junction2.addIncomingEdge("gneE0");
        junction2.addOutgoingEdge("-gneE0");
        junction2.addOutgoingEdge("gneE2");
        junction2.addIncomingEdge("-gneE2");
        junction3.addIncomingEdge("gneE2");
        junction3.addOutgoingEdge("-gneE2");
        
        System.out.println("   " + road1);
        System.out.println("   " + road2);
        System.out.println("   " + road3);
        System.out.println("   " + road4);
        System.out.println();
        
        System.out.println("3. Creating Traffic Light...");
        TrafficLight trafficLight = new TrafficLight("TL_J2");
        
        TrafficLightPhase phase0 = new TrafficLightPhase(0, "GGrr", 30, "Main Green");
        TrafficLightPhase phase1 = new TrafficLightPhase(1, "yyrr", 3, "Main Yellow");
        TrafficLightPhase phase2 = new TrafficLightPhase(2, "rrGG", 25, "Cross Green");
        TrafficLightPhase phase3 = new TrafficLightPhase(3, "rryy", 3, "Cross Yellow");
        
        trafficLight.addPhase(phase0);
        trafficLight.addPhase(phase1);
        trafficLight.addPhase(phase2);
        trafficLight.addPhase(phase3);
        
        junction2.setTrafficLight(trafficLight);
        
        System.out.println("   " + trafficLight);
        for (TrafficLightPhase phase : trafficLight.getPhases()) {
            System.out.println("      " + phase);
        }
        System.out.println();
        
        System.out.println("4. Creating Vehicles...");
        Vehicle vehicle1 = new Vehicle("vehicle_0", "passenger");
        vehicle1.updateFull("gneE0", "gneE0_0", 10.5, 150.0, 0.5, 90.0);
        vehicle1.setColor("255,0,0");
        
        Vehicle vehicle2 = new Vehicle("vehicle_1", "passenger");
        vehicle2.updateFull("-gneE2", "-gneE2_0", 12.3, 50.0, -0.3, 0.0);
        vehicle2.setColor("0,0,255");
        
        Vehicle vehicle3 = new Vehicle("vehicle_2", "bus");
        vehicle3.updateFull("gneE0", "gneE0_0", 8.2, 200.0, 0.0, 90.0);
        vehicle3.setColor("0,255,0");
        
        road1.addVehicle(vehicle1);
        road1.addVehicle(vehicle3);
        road4.addVehicle(vehicle2);
        
        System.out.println("   " + vehicle1);
        System.out.println("      Stopped: " + vehicle1.isStopped());
        System.out.println("      Accelerating: " + vehicle1.isAccelerating());
        System.out.println("   " + vehicle2);
        System.out.println("      Braking: " + vehicle2.isBraking());
        System.out.println("   " + vehicle3);
        System.out.println();
        
        System.out.println("5. Simulating Traffic Flow...");
        System.out.println("   Initial state:");
        displaySimulationState(road1, road4, trafficLight);
        
        for (int step = 1; step <= 10; step++) {
            System.out.println("\n   --- Step " + step + " ---");
            
            trafficLight.advanceTime(1.0);
            if (trafficLight.getRemainingTime() <= 0) {
                int nextPhase = (trafficLight.getCurrentPhase() + 1) % 4;
                Map<Integer, Integer> durations = new HashMap<>();
                durations.put(nextPhase, trafficLight.getPhases().get(nextPhase).getDuration());
                trafficLight.update(nextPhase, durations);
            }
            
            for (Vehicle v : road1.getVehicles()) {
                double newPos = v.getPosition() + v.getSpeed();
                v.setPosition(newPos);
                if (newPos >= road1.getLength()) {
                    System.out.println("   Vehicle " + v.getId() + " reached end of road!");
                }
            }
            
            displaySimulationState(road1, road4, trafficLight);
        }
        
        System.out.println("\n6. Simulation Statistics:");
        System.out.println("   Road gneE0:");
        System.out.println("      Occupancy: " + String.format("%.2f%%", road1.getOccupancy() * 100));
        System.out.println("      Average Speed: " + String.format("%.2f m/s", road1.getAverageSpeed()));
        System.out.println("      Vehicle Count: " + road1.getVehicles().size());
        
        System.out.println("\n   Junction J2:");
        System.out.println("      Has Traffic Light: " + junction2.hasTrafficLight());
        System.out.println("      Distance to J1: " + String.format("%.2f m", junction2.distanceTo(junction1)));
        System.out.println("      Distance to J3: " + String.format("%.2f m", junction2.distanceTo(junction3)));
        
        System.out.println("\n=== Demo Complete ===");
    }
    
    private static void displaySimulationState(Road road1, Road road4, TrafficLight tl) {
        System.out.println("   Traffic Light: Phase " + tl.getCurrentPhase() + 
                         " (" + tl.getCurrentPhaseObject().getName() + 
                         "), Time remaining: " + String.format("%.1f", tl.getRemainingTime()) + "s");
        System.out.println("   Road " + road1.getId() + " vehicles: " + road1.getVehicles().size() +
                         ", Avg speed: " + String.format("%.2f", road1.getAverageSpeed()) + " m/s");
        System.out.println("   Road " + road4.getId() + " vehicles: " + road4.getVehicles().size() +
                         ", Avg speed: " + String.format("%.2f", road4.getAverageSpeed()) + " m/s");
    }
}