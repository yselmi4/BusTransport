package com.example.bustransport.models;

public class Booking {

    public static final String STATUS_CONFIRMED = "Confirmed";
    public static final String STATUS_PENDING   = "Pending";

    private String bookingId;
    private String routeNumber;
    private String routeName;
    private String origin;
    private String destination;
    private String departureTime;
    private String date;
    private String fare;
    private String status;
    private String passengerName;
    private String tripType;

    public Booking(String bookingId, String routeNumber, String routeName,
                   String origin, String destination, String departureTime,
                   String date, String fare, String status,
                   String passengerName, String tripType) {
        this.bookingId     = bookingId;
        this.routeNumber   = routeNumber;
        this.routeName     = routeName;
        this.origin        = origin;
        this.destination   = destination;
        this.departureTime = departureTime;
        this.date          = date;
        this.fare          = fare;
        this.status        = status;
        this.passengerName = passengerName;
        this.tripType      = tripType;
    }

    public String getBookingId()     { return bookingId; }
    public String getRouteNumber()   { return routeNumber; }
    public String getRouteName()     { return routeName; }
    public String getOrigin()        { return origin; }
    public String getDestination()   { return destination; }
    public String getDepartureTime() { return departureTime; }
    public String getDate()          { return date; }
    public String getFare()          { return fare; }
    public String getStatus()        { return status; }
    public String getPassengerName() { return passengerName; }
    public String getTripType()      { return tripType; }
    public void setStatus(String s)  { this.status = s; }

    /** Serialise to pipe-delimited string for SharedPreferences. */
    public String serialize() {
        return bookingId + "|" + routeNumber + "|" + routeName + "|" +
               origin + "|" + destination + "|" + departureTime + "|" +
               date + "|" + fare + "|" + status + "|" + passengerName + "|" + tripType;
    }

    /** Deserialise. Returns null on malformed data. */
    public static Booking deserialize(String data) {
        try {
            String[] p = data.split("\\|", -1);
            if (p.length < 11) return null;
            return new Booking(p[0], p[1], p[2], p[3], p[4],
                               p[5], p[6], p[7], p[8], p[9], p[10]);
        } catch (Exception e) {
            return null;
        }
    }
}
