package com.example.bustransport.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.adapters.ScheduleAdapter;
import com.example.bustransport.data.RouteRepository;
import com.example.bustransport.models.Schedule;

import java.util.List;

/**
 * ScheduleActivity — displays all stops and departure/arrival times for a chosen route.
 * Receives route data via Intent extras from RoutesActivity.
 * "Book a Seat" button navigates to BookingActivity.
 */
public class ScheduleActivity extends AppCompatActivity {

    // Intent extra keys (must match what RoutesActivity sends)
    public static final String EXTRA_ROUTE_ID    = "routeId";
    public static final String EXTRA_ROUTE_NUM   = "routeNumber";
    public static final String EXTRA_ROUTE_NAME  = "routeName";
    public static final String EXTRA_ORIGIN      = "origin";
    public static final String EXTRA_DESTINATION = "destination";
    public static final String EXTRA_FARE        = "fare";
    public static final String EXTRA_DURATION    = "duration";
    public static final String EXTRA_FREQUENCY   = "frequency";

    private int routeId;
    private String routeNumber, routeName, origin, destination, fare, duration, frequency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        // Unpack Intent extras
        routeId     = getIntent().getIntExtra(EXTRA_ROUTE_ID, -1);
        routeNumber = getIntent().getStringExtra(EXTRA_ROUTE_NUM);
        routeName   = getIntent().getStringExtra(EXTRA_ROUTE_NAME);
        origin      = getIntent().getStringExtra(EXTRA_ORIGIN);
        destination = getIntent().getStringExtra(EXTRA_DESTINATION);
        fare        = getIntent().getStringExtra(EXTRA_FARE);
        duration    = getIntent().getStringExtra(EXTRA_DURATION);
        frequency   = getIntent().getStringExtra(EXTRA_FREQUENCY);

        // Bind header views
        TextView btnBack           = findViewById(R.id.btnBack);
        TextView tvRouteChip       = findViewById(R.id.tvRouteChip);
        TextView tvRouteNameHeader = findViewById(R.id.tvRouteNameHeader);
        TextView tvFareHeader      = findViewById(R.id.tvFareHeader);
        TextView tvOriginHeader    = findViewById(R.id.tvOriginHeader);
        TextView tvDestHeader      = findViewById(R.id.tvDestinationHeader);
        TextView tvFrequency       = findViewById(R.id.tvFrequency);
        RecyclerView rvSchedule    = findViewById(R.id.rvSchedule);
        Button btnBookSeat         = findViewById(R.id.btnBookSeat);

        // Populate header
        tvRouteChip.setText(routeNumber);
        tvRouteNameHeader.setText(routeName);
        tvFareHeader.setText(fare);
        tvOriginHeader.setText(origin);
        tvDestHeader.setText(destination);
        tvFrequency.setText(frequency);

        btnBack.setOnClickListener(v -> finish());

        // Load and display schedule stops
        List<Schedule> schedules = RouteRepository.getSchedulesForRoute(routeId);
        rvSchedule.setLayoutManager(new LinearLayoutManager(this));
        rvSchedule.setAdapter(new ScheduleAdapter(schedules));

        // Navigate to booking screen
        btnBookSeat.setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("routeId",     routeId);
            i.putExtra("routeNumber", routeNumber);
            i.putExtra("routeName",   routeName);
            i.putExtra("origin",      origin);
            i.putExtra("destination", destination);
            i.putExtra("fare",        fare);
            // Pass first departure time from schedule if available
            if (schedules != null && !schedules.isEmpty()) {
                i.putExtra("departureTime", schedules.get(0).getDeparture());
            }
            startActivity(i);
        });
    }
}
