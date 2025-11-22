import core.simulation.SimulationManager;
import core.model.*;

import java.util.Scanner;

/**
 * Main entry point for the Traffic Simulation System
 * Connects to SUMO and manages the simulation
 */
public class Main {
    
    private static final int REMOTE_PORT = 8813;
    private static final int DEFAULT_STEPS = 1000;
    private static final int DISPLAY_INTERVAL = 50;
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   Real-Time Traffic Simulation System                 ║");
        System.out.println("║   SUMO + Java Integration                             ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();
        
        SimulationManager manager = new SimulationManager();
        Scanner scanner = new Scanner(System.in);
        
        try {
            // Step 1: Initialize connection
            System.out.println("[1/3] Connecting to SUMO...");
            System.out.println("      Make sure SUMO is running with:");
            System.out.println("      sumo --remote-port " + REMOTE_PORT + " -c sumo-config/demo.sumocfg");
            System.out.println();
            
            manager.initialize(REMOTE_PORT);
            System.out.println("✓ Connected to SUMO successfully!");
            System.out.println();
            
            // Step 2: Initialize network
            System.out.println("[2/3] Initializing network model...");
            manager.initializeNetwork();
            System.out.println("✓ Network initialized!");
            System.out.println();
            
            // Step 3: Choose simulation mode
            System.out.println("[3/3] Choose simulation mode:");
            System.out.println("      1. Auto run (" + DEFAULT_STEPS + " steps)");
            System.out.println("      2. Step-by-step (press Enter for each step)");
            System.out.println("      3. Continuous (Ctrl+C to stop)");
            System.out.print("\nYour choice (1/2/3): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println();
            
            switch (choice) {
                case "1":
                    runAutoMode(manager, DEFAULT_STEPS);
                    break;
                case "2":
                    runStepByStepMode(manager, scanner);
                    break;
                case "3":
                    runContinuousMode(manager);
                    break;
                default:
                    System.out.println("Invalid choice. Running auto mode...");
                    runAutoMode(manager, DEFAULT_STEPS);
            }
            
        } catch (Exception e) {
            System.err.println("\n✗ Error occurred:");
            System.err.println("  " + e.getMessage());
            e.printStackTrace();
            
        } finally {
            System.out.println("\n" + manager.getStatistics());
            manager.close();
            scanner.close();
            System.out.println("\n✓ Simulation ended. Goodbye!");
        }
    }
    
    /**
     * Auto run mode - runs for specified number of steps
     */
    private static void runAutoMode(SimulationManager manager, int steps) throws Exception {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  Running AUTO MODE (" + steps + " steps)");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println();
        
        for (int i = 1; i <= steps; i++) {
            manager.step();
            
            // Display progress every DISPLAY_INTERVAL steps
            if (i % DISPLAY_INTERVAL == 0) {
                displayProgress(manager, i, steps);
            }
            
            // Small delay for visibility
            Thread.sleep(10);
        }
        
        System.out.println("\n✓ Auto run completed!");
    }
    
    /**
     * Step-by-step mode - waits for user input between steps
     */
    private static void runStepByStepMode(SimulationManager manager, Scanner scanner) throws Exception {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  Running STEP-BY-STEP MODE");
        System.out.println("  Press Enter for next step, 'q' to quit");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println();
        
        int step = 0;
        while (true) {
            System.out.print("Step " + (++step) + " - Press Enter (or 'q' to quit): ");
            String input = scanner.nextLine();
            
            if (input.equalsIgnoreCase("q")) {
                break;
            }
            
            manager.step();
            displayCurrentState(manager);
        }
        
        System.out.println("\n✓ Step-by-step mode ended!");
    }
    
    /**
     * Continuous mode - runs until interrupted
     */
    private static void runContinuousMode(SimulationManager manager) throws Exception {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  Running CONTINUOUS MODE");
        System.out.println("  Press Ctrl+C to stop");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println();
        
        // Add shutdown hook for graceful termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\nShutdown signal received...");
            manager.close();
        }));
        
        int step = 0;
        while (manager.isRunning()) {
            manager.step();
            step++;
            
            if (step % DISPLAY_INTERVAL == 0) {
                displayProgress(manager, step, -1);
            }
            
            Thread.sleep(100); // 100ms between steps
        }
    }
    
    /**
     * Display progress information
     */
    private static void displayProgress(SimulationManager manager, int currentStep, int totalSteps) {
        String progress = totalSteps > 0 
            ? String.format("[%d/%d]", currentStep, totalSteps)
            : "[" + currentStep + "]";
        
        System.out.printf("%s Time: %.2fs | Vehicles: %d | Step: %d\n",
            progress,
            manager.getSimulationTime(),
            manager.getAllVehicles().size(),
            manager.getStepCount()
        );
    }
    
    /**
     * Display detailed current state
     */
    private static void displayCurrentState(SimulationManager manager) {
        System.out.println("\n--- Current State ---");
        System.out.printf("Time: %.2fs | Step: %d\n", 
            manager.getSimulationTime(), 
            manager.getStepCount()
        );
        
        System.out.println("Vehicles (" + manager.getAllVehicles().size() + "):");
        for (Vehicle v : manager.getAllVehicles().values()) {
            System.out.printf("  • %s: %.2f m/s on %s\n", 
                v.getId(), v.getSpeed(), v.getEdge());
        }
        
        System.out.println("Roads:");
        for (Road r : manager.getAllRoads().values()) {
            if (r.getVehicles().size() > 0) {
                System.out.printf("  • %s: %d vehicles, avg speed %.2f m/s\n",
                    r.getId(), r.getVehicles().size(), r.getAverageSpeed());
            }
        }
        
        System.out.println();
    }
}