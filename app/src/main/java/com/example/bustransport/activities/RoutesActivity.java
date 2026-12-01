package com.example.bustransport.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.adapters.RouteAdapter;
import com.example.bustransport.data.RouteRepository;
import com.example.bustransport.models.BusRoute;

import java.util.ArrayList;
import java.util.List;

/**
 * RoutesActivity — shows the full list of available bus routes.
 * Optionally filtered by transport type (passed via Intent extra "transportType").
 * Tapping a route opens ScheduleActivity.
 */
public class RoutesActivity extends AppCompatActivity implements RouteAdapter.OnRouteClickListener {

    private RecyclerView rvRoutes;
    private TextView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_routes);

        rvRoutes = findViewById(R.id.rvRoutes);
        btnBack  = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        // Optional filter from Dashboard transport card taps
        String filterType = getIntent().getStringExtra("transportType");

        loadRoutes(filterType);
    }

    /** Loads and (optionally) filters the route list. */
    private void loadRoutes(String filterType) {
        List<BusRoute> all = RouteRepository.getRoutes();

        List<BusRoute> filtered;
        if (filterType == null || filterType.isEmpty()) {
            filtered = all;
        } else {
            filtered = new ArrayList<>();
            for (BusRoute r : all) {
                if (r.getType().equalsIgnoreCase(filterType)) {
                    filtered.add(r);
                }
            }
        }

        rvRoutes.setLayoutManager(new LinearLayoutManager(this));
        rvRoutes.setAdapter(new RouteAdapter(filtered, this));
    }

    /** Called when user taps a route card — opens the schedule for that route. */
    @Override
    public void onRouteClick(BusRoute route) {
        Intent i = new Intent(this, ScheduleActivity.class);
        i.putExtra("routeId",     route.getId());
        i.putExtra("routeNumber", route.getRouteNumber());
        i.putExtra("routeName",   route.getRouteName());
        i.putExtra("origin",      route.getOrigin());
        i.putExtra("destination", route.getDestination());
        i.putExtra("fare",        route.getFare());
        i.putExtra("duration",    route.getDuration());
        i.putExtra("frequency",   route.getFrequency());
        startActivity(i);
    }
}
