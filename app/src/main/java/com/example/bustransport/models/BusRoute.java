package com.example.bustransport.models;

/**
 * Model class representing a Bus Route.
 * Contains all metadata about a single bus route.
 */
public class BusRoute {

    private int id;
    private String routeNumber;
    private String routeName;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private double fareAmount;
    private String duration;
    private String[] stops;
    private String transportType;
    private int availableSeats;

    public BusRoute(int id, String routeNumber, String routeName,
                    String origin, String destination,
                    String departureTime, String arrivalTime,
                    double fareAmount, String duration,
                    String[] stops, String transportType, int availableSeats) {
        this.id = id;
        this.routeNumber = routeNumber;
        this.routeName = routeName;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.fareAmount = fareAmount;
        this.duration = duration;
        this.stops = stops;
        this.transportType = transportType;
        this.availableSeats = availableSeats;
    }

    // --- Getters ---
    public int getId()             { return id; }
    public String getRouteNumber() { return routeNumber; }
    public String getRouteName()   { return routeName; }
    public String getOrigin()      { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime()   { return arrivalTime; }
    public double getFareAmount()    { return fareAmount; }
    public String getFare() { return String.format("%.3f TND", fareAmount); }
    public String getDuration()    { return duration; }
    public String[] getStops()     { return stops; }
    public String getTransportType() { return transportType; }
    public String getType() { return transportType; }
    public String getFrequency() { return "Every 15 min"; } // Placeholder or add field
    public int getAvailableSeats() { return availableSeats; }
}
