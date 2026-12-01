package com.example.bustransport.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.models.BusRoute;

import java.util.List;

/**
 * RouteAdapter binds a list of BusRoute objects to RecyclerView item views (item_route.xml).
 * Communicates item clicks back to the host via OnRouteClickListener.
 */
public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.RouteViewHolder> {

    /** Callback so Activities can react to a route being tapped. */
    public interface OnRouteClickListener {
        void onRouteClick(BusRoute route);
    }

    private final List<BusRoute> routes;
    private final OnRouteClickListener listener;

    public RouteAdapter(List<BusRoute> routes, OnRouteClickListener listener) {
        this.routes   = routes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_route, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        holder.bind(routes.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return routes != null ? routes.size() : 0;
    }

    // -------------------------------------------------------------------------
    // ViewHolder
    // -------------------------------------------------------------------------
    static class RouteViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvRouteIcon;
        private final TextView tvRouteNumber;
        private final TextView tvRouteType;
        private final TextView tvRouteName;
        private final TextView tvOrigin;
        private final TextView tvDestination;
        private final TextView tvFare;
        private final TextView tvDuration;

        RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRouteIcon    = itemView.findViewById(R.id.tvRouteIcon);
            tvRouteNumber  = itemView.findViewById(R.id.tvRouteNumber);
            tvRouteType    = itemView.findViewById(R.id.tvRouteType);
            tvRouteName    = itemView.findViewById(R.id.tvRouteName);
            tvOrigin       = itemView.findViewById(R.id.tvOrigin);
            tvDestination  = itemView.findViewById(R.id.tvDestination);
            tvFare         = itemView.findViewById(R.id.tvFare);
            tvDuration     = itemView.findViewById(R.id.tvDuration);
        }

        void bind(final BusRoute route, final OnRouteClickListener listener) {
            // Choose emoji based on transport type
            String icon = emojiForType(route.getType());
            tvRouteIcon.setText(icon);

            tvRouteNumber.setText(route.getRouteNumber());
            tvRouteType.setText(route.getType());
            tvRouteName.setText(route.getRouteName());
            tvOrigin.setText(route.getOrigin());
            tvDestination.setText(route.getDestination());
            tvFare.setText(route.getFare());
            tvDuration.setText(route.getDuration());

            // Propagate tap event to the Activity
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRouteClick(route);
            });
        }

        /** Returns the right emoji icon for each transport type. */
        private String emojiForType(String type) {
            if (type == null) return "🚌";
            switch (type) {
                case "Train": return "🚆";
                case "Taxi":  return "🚕";
                case "Truck": return "🚛";
                default:      return "🚌";
            }
        }
    }
}
