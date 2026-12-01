package com.example.bustransport.models;

/**
 * Model representing a single schedule entry for a bus route.
 * Holds departure time, arrival time, and stop name.
 */
public class Schedule {

    private String departure;
    private String arrival;
    private String stopName;
    private boolean isOrigin;
    private boolean isDestination;

    public Schedule(String departure, String arrival, String stopName,
                    boolean isOrigin, boolean isDestination) {
        this.departure = departure;
        this.arrival = arrival;
        this.stopName = stopName;
        this.isOrigin = isOrigin;
        this.isDestination = isDestination;
    }

    public String getDeparture()    { return departure; }
    public String getArrival()      { return arrival; }
    public String getStopName()     { return stopName; }
    public boolean isOrigin()       { return isOrigin; }
    public boolean isDestination()  { return isDestination; }
}
