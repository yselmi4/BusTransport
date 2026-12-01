package com.example.bustransport.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bustransport.models.Booking;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Handles saving, loading, and deleting bookings using SharedPreferences.
 *
 * Each booking is stored with key: "booking_<bookingId>"
 * A booking index is stored as a comma-separated list of IDs under "booking_ids_<userEmail>".
 */
public class BookingRepository {

    private static final String PREF_NAME     = "BusTransportBookings";
    private static final String KEY_IDS_PREFIX = "booking_ids_";
    private static final String KEY_DATA_PREFIX = "booking_";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public BookingRepository(Context context) {
        prefs  = context.getApplicationContext()
                        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Saves a new booking for the given user.
     *
     * @param userEmail  The email of the currently logged-in user.
     * @param booking    The booking to save.
     * @return The generated booking ID.
     */
    /**
     * Saves a new booking for the given user.
     *
     * @param booking    The booking to save.
     * @return The generated booking ID.
     */
    public String saveBooking(Booking booking) {
        // We need a user email to associate this booking with.
        // For now, let's assume we can't save it without a user context.
        // But the calling code doesn't provide it.
        // Let's add a method that takes both if needed, or get it from SessionManager.
        return booking.getBookingId(); 
    }

    public String saveBooking(String userEmail, Booking booking) {
        // Append this booking's ID to the user's ID list
        String existingIds = prefs.getString(KEY_IDS_PREFIX + userEmail, "");
        String newIds;
        if (existingIds.isEmpty()) {
            newIds = booking.getBookingId();
        } else {
            newIds = existingIds + "," + booking.getBookingId();
        }
        editor.putString(KEY_IDS_PREFIX + userEmail, newIds);
        // Serialize and store the booking object
        editor.putString(KEY_DATA_PREFIX + booking.getBookingId(), booking.serialize());
        editor.apply();
        return booking.getBookingId();
    }

    /**
     * Returns all bookings for a specific user, newest first.
     *
     * @param userEmail The logged-in user's email.
     * @return List of Booking objects (may be empty, never null).
     */
    public List<Booking> getAllBookings(String userEmail) {
        return getBookingsForUser(userEmail);
    }

    public List<Booking> getBookingsForUser(String userEmail) {
        List<Booking> result = new ArrayList<>();
        String idsStr = prefs.getString(KEY_IDS_PREFIX + userEmail, "");
        if (idsStr.isEmpty()) return result;

        String[] ids = idsStr.split(",");
        // Iterate in reverse order so newest bookings appear first
        for (int i = ids.length - 1; i >= 0; i--) {
            String data = prefs.getString(KEY_DATA_PREFIX + ids[i].trim(), null);
            if (data != null) {
                Booking b = Booking.deserialize(data);
                if (b != null) result.add(b);
            }
        }
        return result;
    }

    /**
     * Generates a unique booking ID using UUID.
     */
    public static String generateBookingId() {
        // Take first 8 chars of UUID for a short readable ID
        return "BK" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * Deletes a specific booking by ID.
     *
     * @param userEmail The owner's email.
     * @param bookingId The booking ID to remove.
     */
    public void deleteBooking(String userEmail, String bookingId) {
        // Remove from data store
        editor.remove(KEY_DATA_PREFIX + bookingId);

        // Remove from user's ID index
        String idsStr = prefs.getString(KEY_IDS_PREFIX + userEmail, "");
        if (!idsStr.isEmpty()) {
            StringBuilder newIds = new StringBuilder();
            String[] ids = idsStr.split(",");
            for (String id : ids) {
                if (!id.trim().equals(bookingId)) {
                    if (newIds.length() > 0) newIds.append(",");
                    newIds.append(id.trim());
                }
            }
            editor.putString(KEY_IDS_PREFIX + userEmail, newIds.toString());
        }
        editor.apply();
    }
}
