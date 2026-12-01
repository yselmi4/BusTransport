package com.example.bustransport.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bustransport.R;
import com.example.bustransport.data.BookingRepository;
import com.example.bustransport.data.SessionManager;
import com.example.bustransport.models.Booking;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * BookingActivity — collects passenger details and confirms a seat booking.
 * Saves the booking to SharedPreferences via BookingRepository.
 * Navigates to BuyTicketActivity on confirmation.
 */
public class BookingActivity extends AppCompatActivity {

    private TextView tvBookRouteChip, tvBookRouteName;
    private TextView tvBookOrigin, tvBookDestination;
    private TextView tvBookDeparture, tvBookFare;
    private EditText etPassengerName;
    private TextView tabOneWay, tabRoundTrip;
    private Button btnConfirmBooking;
    private TextView btnBack;

    // Route data received from ScheduleActivity
    private int    routeId;
    private String routeNumber, routeName, origin, destination, fare, departureTime;

    // Currently selected trip type
    private String selectedTripType = "One Way";

    private BookingRepository bookingRepository;
    private SessionManager    sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        bookingRepository = new BookingRepository(this);
        sessionManager    = new SessionManager(this);

        // Unpack route data
        routeId       = getIntent().getIntExtra("routeId", -1);
        routeNumber   = getIntent().getStringExtra("routeNumber");
        routeName     = getIntent().getStringExtra("routeName");
        origin        = getIntent().getStringExtra("origin");
        destination   = getIntent().getStringExtra("destination");
        fare          = getIntent().getStringExtra("fare");
        departureTime = getIntent().getStringExtra("departureTime");

        bindViews();
        populateRouteDetails();
        setupTripTypeTabs();

        btnBack.setOnClickListener(v -> finish());
        btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    private void bindViews() {
        tvBookRouteChip  = findViewById(R.id.tvBookRouteChip);
        tvBookRouteName  = findViewById(R.id.tvBookRouteName);
        tvBookOrigin     = findViewById(R.id.tvBookOrigin);
        tvBookDestination = findViewById(R.id.tvBookDestination);
        tvBookDeparture  = findViewById(R.id.tvBookDeparture);
        tvBookFare       = findViewById(R.id.tvBookFare);
        etPassengerName  = findViewById(R.id.etPassengerName);
        tabOneWay        = findViewById(R.id.tabOneWay);
        tabRoundTrip     = findViewById(R.id.tabRoundTrip);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);
        btnBack          = findViewById(R.id.btnBack);
    }

    /** Fills in the route details card from Intent data. */
    private void populateRouteDetails() {
        if (routeNumber   != null) tvBookRouteChip.setText(routeNumber);
        if (routeName     != null) tvBookRouteName.setText(routeName);
        if (origin        != null) tvBookOrigin.setText(origin);
        if (destination   != null) tvBookDestination.setText(destination);
        if (departureTime != null) tvBookDeparture.setText(departureTime);
        if (fare          != null) tvBookFare.setText(fare);

        // Pre-fill passenger name from session
        String name = sessionManager.getUserName();
        if (name != null) etPassengerName.setText(name);
    }

    /** Handles One Way / Round Trip tab selection. */
    private void setupTripTypeTabs() {
        tabOneWay.setOnClickListener(v -> selectTripType("One Way"));
        tabRoundTrip.setOnClickListener(v -> selectTripType("Round Trip"));
        selectTripType("One Way"); // default
    }

    private void selectTripType(String type) {
        selectedTripType = type;
        if ("One Way".equals(type)) {
            tabOneWay.setBackgroundResource(R.drawable.bg_button_primary);
            tabOneWay.setTextColor(Color.WHITE);
            tabRoundTrip.setBackgroundResource(android.R.color.transparent);
            tabRoundTrip.setTextColor(Color.parseColor("#6B7280"));
        } else {
            tabRoundTrip.setBackgroundResource(R.drawable.bg_button_primary);
            tabRoundTrip.setTextColor(Color.WHITE);
            tabOneWay.setBackgroundResource(android.R.color.transparent);
            tabOneWay.setTextColor(Color.parseColor("#6B7280"));
        }
    }

    /** Validates input, creates a Booking object, saves it, and proceeds. */
    private void confirmBooking() {
        String passengerName = etPassengerName.getText().toString().trim();

        if (TextUtils.isEmpty(passengerName)) {
            etPassengerName.setError("Passenger name is required");
            etPassengerName.requestFocus();
            return;
        }

        // Generate today's date string
        String today = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                .format(new Date());

        String userEmail = sessionManager.getUserEmail();
        String bookingId = BookingRepository .generateBookingId();

        // Create booking with PENDING status initially (confirmed after "payment")
        Booking booking = new Booking(
                bookingId,
                routeNumber != null ? routeNumber : "N/A",
                routeName   != null ? routeName   : "Unknown Route",
                origin      != null ? origin      : "—",
                destination != null ? destination : "—",
                departureTime != null ? departureTime : "—",
                today,
                fare != null ? fare : "0.000 TND",
                Booking.STATUS_PENDING,
                passengerName,
                selectedTripType
        );

        // Persist the booking
        bookingRepository.saveBooking(userEmail, booking);

        Toast.makeText(this, "Booking created! Proceeding to payment...", Toast.LENGTH_SHORT).show();

        // Open BuyTicket screen to complete "payment"
        Intent i = new Intent(this, BuyTicketActivity.class);
        i.putExtra("bookingId",     bookingId);
        i.putExtra("routeNumber",   routeNumber);
        i.putExtra("routeName",     routeName);
        i.putExtra("origin",        origin);
        i.putExtra("destination",   destination);
        i.putExtra("departureTime", departureTime);
        i.putExtra("date",          today);
        i.putExtra("fare",          fare);
        i.putExtra("passengerName", passengerName);
        i.putExtra("tripType",      selectedTripType);
        startActivity(i);
        finish();
    }
}
