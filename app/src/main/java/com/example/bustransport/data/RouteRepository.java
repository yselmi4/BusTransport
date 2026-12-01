package com.example.bustransport.data;

import com.example.bustransport.models.BusRoute;
import com.example.bustransport.models.Schedule;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides the master list of bus routes.
 * Data is stored as a static Java ArrayList — easy to extend later.
 *
 * TO ADD MORE ROUTES: simply append a new BusRoute(...) call in getRoutes().
 */
public class RouteRepository {

    private RouteRepository() {}  // Static utility class

    /**
     * Returns all available transport routes in Tunisia.
     * Each entry is: id, routeNumber, routeName, from, to,
     *                departure, arrival, fare, duration,
     *                stops[], transportType, availableSeats
     */
    public static List<BusRoute> getRoutes() {
        List<BusRoute> routes = new ArrayList<>();

        // --- Shuttle Bus Routes (Tunis and Suburbs) ---
        routes.add(new BusRoute(
                1, "38B", "Tunis-Ariana Express",
                "Tunis Marine", "Ariana",
                "07:30", "07:55", 0.850, "25 min",
                new String[]{"Tunis Marine", "Avenue de la Liberté", "Cité Ennasr", "Ariana Centre"},
                "Bus", 45
        ));

        routes.add(new BusRoute(
                2, "27", "Carthage Coastal",
                "Tunis Marine", "La Marsa",
                "08:15", "08:50", 1.200, "35 min",
                new String[]{"Tunis Marine", "Goulette", "Carthage Byrsa", "Sidi Bou Said", "La Marsa"},
                "Bus", 50
        ));

        routes.add(new BusRoute(
                3, "102", "Bardo-Manouba",
                "Passage", "Manouba University",
                "08:00", "08:35", 0.700, "35 min",
                new String[]{"Passage", "Bardo Museum", "Denden", "Manouba University"},
                "Bus", 40
        ));

        routes.add(new BusRoute(
                4, "635", "Airport Connector",
                "Tunis Centre", "Tunis-Carthage Airport",
                "06:30", "06:55", 1.500, "25 min",
                new String[]{"Tunis Centre", "Charguia", "Airport Terminal"},
                "Bus", 30
        ));

        // --- Intercity Bus (SNTRI Style) ---
        routes.add(new BusRoute(
                5, "S1", "Tunis-Sousse Express",
                "Bab Alioua", "Sousse Gare",
                "09:00", "11:00", 9.500, "120 min",
                new String[]{"Tunis", "Enfidha", "Sousse"},
                "Bus", 52
        ));

        // --- Train Routes (SNCFT) ---
        routes.add(new BusRoute(
                6, "TGM", "TGM Historic Line",
                "Tunis Marine", "La Marsa",
                "06:00", "06:45", 0.900, "45 min",
                new String[]{"Tunis Marine", "La Goulette", "Carthage", "Sidi Bou Said", "La Marsa"},
                "Train", 150
        ));

        routes.add(new BusRoute(
                7, "R1", "Sahel Metro",
                "Sousse", "Mahdia",
                "10:00", "11:30", 3.500, "90 min",
                new String[]{"Sousse", "Monastir Airport", "Monastir Centre", "Mahdia"},
                "Train", 200
        ));

        // --- Louage (Shared Taxi) ---
        routes.add(new BusRoute(
                8, "L1", "Tunis-Hammamet",
                "Moncef Bey Station", "Hammamet Sud",
                "On demand", "~60 min", 5.500, "60 min",
                new String[]{"Moncef Bey", "Hammamet Nord", "Hammamet Sud"},
                "Taxi", 8
        ));

        routes.add(new BusRoute(
                9, "L2", "Sousse-Kairouan",
                "Sousse Station", "Kairouan Centre",
                "On demand", "~75 min", 6.200, "75 min",
                new String[]{"Sousse", "Kairouan"},
                "Taxi", 8
        ));

        // --- Logistics (Cargo Truck) ---
        routes.add(new BusRoute(
                10, "TR1", "Radès Port Cargo",
                "Radès Port", "Sfax Industrial Zone",
                "22:00", "03:00", 45.000, "5 hours",
                new String[]{"Radès", "Sousse", "Sfax"},
                "Truck", 1
        ));

        return routes;
    }

    public static List<Schedule> getSchedulesForRoute(int routeId) {
        List<Schedule> schedules = new ArrayList<>();
        BusRoute route = getRouteById(routeId);
        if (route != null && route.getStops() != null) {
            String[] stops = route.getStops();
            for (int i = 0; i < stops.length; i++) {
                boolean isOrigin = (i == 0);
                boolean isDestination = (i == stops.length - 1);
                // Mocking times for simplicity
                schedules.add(new Schedule(route.getDepartureTime(), route.getArrivalTime(), stops[i], isOrigin, isDestination));
            }
        }
        return schedules;
    }

    /**
     * Returns routes filtered by transport type.
     *
     * @param type One of "Bus", "Train", "Taxi", "Truck"
     */
    public static List<BusRoute> getRoutesByType(String type) {
        List<BusRoute> all      = getRoutes();
        List<BusRoute> filtered = new ArrayList<>();
        for (BusRoute r : all) {
            if (r.getTransportType().equalsIgnoreCase(type)) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    /**
     * Finds a single route by its ID.
     *
     * @return The matching BusRoute, or null if not found.
     */
    public static BusRoute getRouteById(int id) {
        for (BusRoute r : getRoutes()) {
            if (r.getId() == id) return r;
        }
        return null;
    }
}
