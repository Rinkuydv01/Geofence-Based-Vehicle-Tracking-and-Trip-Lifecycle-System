import java.time.Instant;
import java.util.*;

// Geographic coordinate
class GeoPoint {
    double lat;
    double lon;

    GeoPoint(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }
}

// Circular geofence
class Geofence {
    String name;
    GeoPoint center;
    double radiusMeters;

    Geofence(String name, GeoPoint center, double radiusMeters) {
        this.name = name;
        this.center = center;
        this.radiusMeters = radiusMeters;
    }
}

// Employee pickup location
class PickupPoint {
    String employeeId;
    Geofence geofence;
    boolean arrived = false;

    PickupPoint(String employeeId, Geofence geofence) {
        this.employeeId = employeeId;
        this.geofence = geofence;
    }
}

// Incoming GPS event
class LocationEvent {
    String vehicleId;
    String tripId;
    GeoPoint location;
    double speedKmph;
    Instant timestamp;

    LocationEvent(String vehicleId,
                  String tripId,
                  GeoPoint location,
                  double speedKmph,
                  Instant timestamp) {
        this.vehicleId = vehicleId;
        this.tripId = tripId;
        this.location = location;
        this.speedKmph = speedKmph;
        this.timestamp = timestamp;
    }
}

// Trip states
enum TripStatus {
    STARTED,
    IN_PROGRESS,
    COMPLETED
}

// Trip model
class Trip {

    String tripId;
    String vehicleId;
    Geofence officeGeofence;
    List<PickupPoint> pickupPoints;

    TripStatus status = TripStatus.STARTED;
    Instant startTime;
    Instant endTime;

    Trip(String tripId,
         String vehicleId,
         Geofence officeGeofence,
         List<PickupPoint> pickupPoints) {

        this.tripId = tripId;
        this.vehicleId = vehicleId;
        this.officeGeofence = officeGeofence;
        this.pickupPoints = pickupPoints;
    }

    // Check if all pickups are completed
    boolean allPickupsDone() {
        for (PickupPoint p : pickupPoints) {
            if (!p.arrived) return false;
        }
        return true;
    }
}

// Core processing engine
class TripEngine {

    // Process one location event
    void processLocation(Trip trip, LocationEvent event) {

        if (!trip.tripId.equals(event.tripId)
                || !trip.vehicleId.equals(event.vehicleId)) {
            return;
        }

        if (trip.status == TripStatus.STARTED) {
            trip.status = TripStatus.IN_PROGRESS;
            trip.startTime = event.timestamp;
        }

        // Pickup detection
        for (PickupPoint p : trip.pickupPoints) {
            if (!p.arrived && isInside(event.location, p.geofence)) {
                p.arrived = true;
                System.out.println("Pickup completed for " + p.employeeId);
            }
        }

        // Auto complete at office
        if (trip.status == TripStatus.IN_PROGRESS
                && trip.allPickupsDone()
                && isInside(event.location, trip.officeGeofence)) {

            trip.status = TripStatus.COMPLETED;
            trip.endTime = event.timestamp;
            System.out.println("Trip completed at office.");
        }
    }

    // Geofence check
    private boolean isInside(GeoPoint point, Geofence geofence) {
        return haversine(point, geofence.center) <= geofence.radiusMeters;
    }

    // Distance in meters
    private double haversine(GeoPoint a, GeoPoint b) {

        double lat1 = Math.toRadians(a.lat);
        double lon1 = Math.toRadians(a.lon);
        double lat2 = Math.toRadians(b.lat);
        double lon2 = Math.toRadians(b.lon);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double x =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                        + Math.cos(lat1) * Math.cos(lat2)
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));

        return 6_371_000 * c;
    }
}

public class Main {

    public static void main(String[] args) {

        // Jalandhar office
        Geofence office =
                new Geofence("Jalandhar Office",
                        new GeoPoint(31.3260, 75.5762),
                        200);

        // LPU pickups
        List<PickupPoint> pickups = new ArrayList<>();

        pickups.add(
                new PickupPoint("emp1",
                        new Geofence("LPU Campus",
                                new GeoPoint(31.2550, 75.7050),
                                150)));

        pickups.add(
                new PickupPoint("emp2",
                        new Geofence("LPU Hostel",
                                new GeoPoint(31.2560, 75.7060),
                                150)));

        Trip trip = new Trip("TRIP-1", "VEH-1", office, pickups);

        TripEngine engine = new TripEngine();

        Instant base = Instant.now();

        List<LocationEvent> events = List.of(

                new LocationEvent("VEH-1", "TRIP-1",
                        new GeoPoint(31.2551, 75.7051),
                        20,
                        base),

                new LocationEvent("VEH-1", "TRIP-1",
                        new GeoPoint(31.2900, 75.6500),
                        40,
                        base.plusSeconds(600)),

                new LocationEvent("VEH-1", "TRIP-1",
                        new GeoPoint(31.3260, 75.5762),
                        5,
                        base.plusSeconds(1200))
        );

        for (LocationEvent e : events) {
            engine.processLocation(trip, e);
        }

        System.out.println("Final Status: " + trip.status);
        System.out.println("Start Time: " + trip.startTime);
        System.out.println("End Time: " + trip.endTime);
    }
}
