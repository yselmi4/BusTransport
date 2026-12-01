package com.example.bustransport.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bustransport.R;
import com.example.bustransport.data.BookingRepository;
import com.example.bustransport.data.SessionManager;
import com.example.bustransport.data.UserRepository;
import com.example.bustransport.models.Booking;

/**
 * BuyTicketActivity — the final "payment" step.
 * Matches the right-panel design (Buy Ticket screen with barcode).
 * On "Buy Ticket": marks booking as Confirmed, deducts fare from balance.
 */
public class BuyTicketActivity extends AppCompatActivity {

    private TextView btnBack;
    private TextView tabOneWay, tabRoundTrip;
    private TextView tvFromStation, tvToStation;
    private TextView tvBusLine, tvDepartureTime, tvDate;
    private TextView tvTotal;
    private Button   btnBuyTicket;

    // Data from BookingActivity
    private String bookingId, routeNumber, routeName;
    private String origin, destination, departureTime, date, fare, passengerName, tripType;

    private BookingRepository bookingRepository;
    private SessionManager    sessionManager;
    private UserRepository    userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_ticket);

        bookingRepository = new BookingRepository(this);
        sessionManager    = new SessionManager(this);
        userRepository    = new UserRepository(this);

        unpackExtras();
        bindViews();
        populateTicket();
        setupTabs();

        btnBack.setOnClickListener(v -> finish());
        btnBuyTicket.setOnClickListener(v -> processPayment());
    }

    private void unpackExtras() {
        bookingId     = getIntent().getStringExtra("bookingId");
        routeNumber   = getIntent().getStringExtra("routeNumber");
        routeName     = getIntent().getStringExtra("routeName");
        origin        = getIntent().getStringExtra("origin");
        destination   = getIntent().getStringExtra("destination");
        departureTime = getIntent().getStringExtra("departureTime");
        date          = getIntent().getStringExtra("date");
        fare          = getIntent().getStringExtra("fare");
        passengerName = getIntent().getStringExtra("passengerName");
        tripType      = getIntent().getStringExtra("tripType");
    }

    private void bindViews() {
        btnBack         = findViewById(R.id.btnBack);
        tabOneWay       = findViewById(R.id.tabOneWay);
        tabRoundTrip    = findViewById(R.id.tabRoundTrip);
        tvFromStation   = findViewById(R.id.tvFromStation);
        tvToStation     = findViewById(R.id.tvToStation);
        tvBusLine       = findViewById(R.id.tvBusLine);
        tvDepartureTime = findViewById(R.id.tvDepartureTime);
        tvDate          = findViewById(R.id.tvDate);
        tvTotal         = findViewById(R.id.tvTotal);
        btnBuyTicket    = findViewById(R.id.btnBuyTicket);
    }

    /** Fills the ticket preview with route data. */
    private void populateTicket() {
        if (origin != null)        tvFromStation.setText(origin);
        if (destination != null)   tvToStation.setText(destination);
        if (routeNumber != null)   tvBusLine.setText("🚌 " + routeNumber);
        if (departureTime != null) tvDepartureTime.setText(departureTime);
        if (date != null)          tvDate.setText(date);
        if (fare != null)          tvTotal.setText("Total : " + fare);
    }

    private void setupTabs() {
        // Reflect the trip type chosen in BookingActivity
        if ("Round Trip".equals(tripType)) {
            setTabSelected(tabRoundTrip, tabOneWay);
        } else {
            setTabSelected(tabOneWay, tabRoundTrip);
        }
        tabOneWay.setOnClickListener(v    -> setTabSelected(tabOneWay, tabRoundTrip));
        tabRoundTrip.setOnClickListener(v -> setTabSelected(tabRoundTrip, tabOneWay));
    }

    private void setTabSelected(TextView selected, TextView other) {
        selected.setBackgroundResource(R.drawable.bg_button_primary);
        selected.setTextColor(Color.WHITE);
        other.setBackgroundResource(android.R.color.transparent);
        other.setTextColor(Color.parseColor("#6B7280"));
    }

    /**
     * Processes mock payment:
     *  1. Deducts fare from card balance (if parseable).
     *  2. Updates booking status to Confirmed.
     *  3. Navigates to MyBookingsActivity.
     */
    private void processPayment() {
        // Attempt to deduct fare from balance
        try {
            if (fare != null) {
                // Strip non-numeric prefix/suffix (e.g. "TND") to get the float value
                String numeric = fare.replaceAll("[^0-9.]", "");
                float fareValue = Float.parseFloat(numeric);
                float current   = sessionManager.getCardBalance();

                if (current < fareValue) {
                    Toast.makeText(this,
                            "Insufficient balance! Please top up on the dashboard.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                float newBalance = current - fareValue;
                sessionManager.updateBalance(newBalance);
                userRepository.updateBalance(sessionManager.getUserEmail(), newBalance);
            }
        } catch (NumberFormatException e) {
            // Fare couldn't be parsed — skip deduction but continue
        }

        // Mark booking as Confirmed in storage
        if (bookingId != null) {
            // Re-create the booking with Confirmed status and overwrite
            Booking confirmed = new Booking(
                    bookingId,
                    routeNumber   != null ? routeNumber   : "",
                    routeName     != null ? routeName     : "",
                    origin        != null ? origin        : "",
                    destination   != null ? destination   : "",
                    departureTime != null ? departureTime : "",
                    date          != null ? date          : "",
                    fare          != null ? fare          : "",
                    Booking.STATUS_CONFIRMED,
                    passengerName != null ? passengerName : "",
                    tripType      != null ? tripType      : "One Way"
            );
            bookingRepository.saveBooking(sessionManager.getUserEmail(), confirmed);
        }

        Toast.makeText(this,
                "🎉 Ticket purchased! Your seat is confirmed.",
                Toast.LENGTH_LONG).show();

        // Go to My Bookings and clear the back stack up to Dashboard
        Intent i = new Intent(this, MyBookingsActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }
}
