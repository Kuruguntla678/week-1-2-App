import java.util.*;

class ParkingSpot {
    String licensePlate;
    long entryTime;
    boolean isOccupied;

    public ParkingSpot() {
        this.licensePlate = null;
        this.entryTime = 0;
        this.isOccupied = false;
    }
}

public class ParkingLot {
    private static final int SIZE = 500;
    private ParkingSpot[] table;
    private int occupiedSpots = 0;
    private int totalProbes = 0;
    private int totalRequests = 0;

    public ParkingLot() {
        table = new ParkingSpot[SIZE];
        for (int i = 0; i < SIZE; i++) {
            table[i] = new ParkingSpot();
        }
    }

    // Simple hash function
    private int hash(String plate) {
        return Math.abs(plate.hashCode()) % SIZE;
    }

    // Park vehicle using linear probing
    public void parkVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;

        while (table[index].isOccupied) {
            index = (index + 1) % SIZE;
            probes++;
        }

        table[index].licensePlate = plate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].isOccupied = true;

        occupiedSpots++;
        totalProbes += probes;
        totalRequests++;

        System.out.println("Parked at spot #" + index + " (" + probes + " probes)");
    }

    // Exit vehicle
    public void exitVehicle(String plate) {
        int index = hash(plate);

        while (table[index].isOccupied) {
            if (table[index].licensePlate.equals(plate)) {
                long exitTime = System.currentTimeMillis();
                long duration = (exitTime - table[index].entryTime) / 1000; // seconds

                double hours = duration / 3600.0;
                double fee = Math.ceil(hours) * 5; // $5 per hour

                table[index].isOccupied = false;
                table[index].licensePlate = null;

                occupiedSpots--;

                System.out.println("Exited from spot #" + index +
                        ", Duration: " + duration + " sec, Fee: $" + fee);
                return;
            }
            index = (index + 1) % SIZE;
        }

        System.out.println("Vehicle not found!");
    }

    // Find nearest available spot (from entrance = index 0)
    public int findNearestAvailable() {
        for (int i = 0; i < SIZE; i++) {
            if (!table[i].isOccupied) {
                return i;
            }
        }
        return -1; // full
    }

    // Statistics
    public void getStatistics() {
        double occupancy = (occupiedSpots * 100.0) / SIZE;
        double avgProbes = totalRequests == 0 ? 0 : (double) totalProbes / totalRequests;

        System.out.println("Occupancy: " + occupancy + "%");
        System.out.println("Average Probes: " + avgProbes);
    }

    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot();

        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");

        lot.exitVehicle("ABC-1234");

        System.out.println("Nearest Free Spot: " + lot.findNearestAvailable());

        lot.getStatistics();
    }
}