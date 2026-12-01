package com.example.bustransport.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.adapters.BookingListAdapter;
import com.example.bustransport.data.BookingRepository;
import com.example.bustransport.data.SessionManager;
import com.example.bustransport.models.Booking;

import java.util.List;

/**
 * MyBookingsActivity — displays the full list of the user's bookings.
 * Shows an empty state if no bookings exist yet.
 */
public class MyBookingsActivity extends AppCompatActivity {

    private RecyclerView  rvBookings;
    private LinearLayout  layoutEmpty;
    private TextView      btnBack;

    private BookingRepository bookingRepository;
    private SessionManager    sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        bookingRepository = new BookingRepository(this);
        sessionManager    = new SessionManager(this);

        bindViews();
        btnBack.setOnClickListener(v -> finish());
        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings(); // Refresh when returning from BuyTicketActivity
    }

    private void bindViews() {
        rvBookings   = findViewById(R.id.rvBookings);
        layoutEmpty  = findViewById(R.id.layoutEmpty);
        btnBack      = findViewById(R.id.btnBack);
    }

    /** Fetches all bookings for the current user and displays them. */
    private void loadBookings() {
        String userEmail    = sessionManager.getUserEmail();
        List<Booking> items = bookingRepository.getAllBookings(userEmail);

        if (items == null || items.isEmpty()) {
            // Show friendly empty state
            rvBookings.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvBookings.setVisibility(View.VISIBLE);
            rvBookings.setLayoutManager(new LinearLayoutManager(this));
            rvBookings.setAdapter(new BookingListAdapter(items, BookingListAdapter.MODE_FULL));
        }
    }
}
