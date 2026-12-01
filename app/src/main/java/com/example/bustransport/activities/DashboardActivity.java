package com.example.bustransport.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.adapters.BookingListAdapter;
import com.example.bustransport.data.BookingRepository;
import com.example.bustransport.data.SessionManager;
import com.example.bustransport.data.UserRepository;
import com.example.bustransport.models.Booking;

import java.util.List;

/**
 * DashboardActivity — the main home screen after login.
 * Shows card balance, transport category cards, and recent booking history.
 * Matches the left-side screen in the design reference.
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView tvBalance, btnTopUp;
    private CardView cardBus, cardTrain, cardTruck, cardTaxi;
    private LinearLayout navHome, navRoutes, navBookings, navProfile;
    private RecyclerView rvHistory;

    private SessionManager    sessionManager;
    private UserRepository    userRepository;
    private BookingRepository bookingRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager    = new SessionManager(this);
        userRepository    = new UserRepository(this);
        bookingRepository = new BookingRepository(this);

        // Safety guard — send to login if no session
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        bindViews();
        setupTransportCards();
        setupBottomNav();
        refreshBalance();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh balance and history every time we return here
        refreshBalance();
        loadHistory();
    }

    private void bindViews() {
        tvBalance   = findViewById(R.id.tvBalance);
        btnTopUp    = findViewById(R.id.btnTopUp);
        cardBus     = findViewById(R.id.cardBus);
        cardTrain   = findViewById(R.id.cardTrain);
        cardTruck   = findViewById(R.id.cardTruck);
        cardTaxi    = findViewById(R.id.cardTaxi);
        rvHistory   = findViewById(R.id.rvHistory);
        navHome     = findViewById(R.id.navHome);
        navRoutes   = findViewById(R.id.navRoutes);
        navBookings = findViewById(R.id.navBookings);
        navProfile  = findViewById(R.id.navProfile);
    }

    /** Updates the balance TextView from the session. */
    private void refreshBalance() {
        float balance = sessionManager.getCardBalance();
        tvBalance.setText(String.format("%.3f", balance));
    }

    /** Sets up the 4 transport category tiles. */
    private void setupTransportCards() {
        cardBus.setOnClickListener(v   -> openRoutes("Bus"));
        cardTrain.setOnClickListener(v -> openRoutes("Train"));
        cardTruck.setOnClickListener(v -> openRoutes("Truck"));
        cardTaxi.setOnClickListener(v  -> openRoutes("Taxi"));

        // Top-up: adds 50 TND to the balance
        btnTopUp.setOnClickListener(v -> {
            float current    = sessionManager.getCardBalance();
            float newBalance = current + 50f;
            sessionManager.updateBalance(newBalance);
            userRepository.updateBalance(sessionManager.getUserEmail(), newBalance);
            refreshBalance();
            Toast.makeText(this, "Topped up 50.000 TND! New balance: " +
                    String.format("%.3f TND", newBalance), Toast.LENGTH_SHORT).show();
        });
    }

    /** Wires up the bottom navigation bar. */
    private void setupBottomNav() {
        navHome.setOnClickListener(v -> { /* already home */ });

        navRoutes.setOnClickListener(v ->
                startActivity(new Intent(this, RoutesActivity.class)));

        navBookings.setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class)));

        navProfile.setOnClickListener(v -> confirmLogout());
    }

    /** Loads the most recent 5 bookings into the horizontal history carousel. */
    private void loadHistory() {
        if (rvHistory == null) return;

        String email = sessionManager.getUserEmail();
        List<Booking> all = bookingRepository.getAllBookings(email);

        if (all.isEmpty()) {
            rvHistory.setAdapter(null);
            return;
        }

        // Show last 5 entries (newest first)
        List<Booking> recent = all.size() > 5 ? all.subList(0, 5) : all;

        rvHistory.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvHistory.setAdapter(new BookingListAdapter(recent, BookingListAdapter.MODE_HISTORY));
    }

    private void openRoutes(String type) {
        Intent i = new Intent(this, RoutesActivity.class);
        i.putExtra("transportType", type);
        startActivity(i);
    }

    /** Confirmation dialog before logout. */
    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    redirectToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void redirectToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
