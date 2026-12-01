package com.example.bustransport.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.models.Schedule;

import java.util.List;

/**
 * ScheduleAdapter binds a list of Schedule stop objects to item_schedule.xml rows.
 * Highlights the origin stop in green and the destination in red.
 */
public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final List<Schedule> schedules;

    public ScheduleAdapter(List<Schedule> schedules) {
        this.schedules = schedules;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_schedule, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        holder.bind(schedules.get(position));
    }

    @Override
    public int getItemCount() {
        return schedules != null ? schedules.size() : 0;
    }

    // -------------------------------------------------------------------------
    // ViewHolder
    // -------------------------------------------------------------------------
    static class ScheduleViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvDot;
        private final TextView tvStopName;
        private final TextView tvStopLabel;
        private final TextView tvDeparture;
        private final TextView tvArrival;

        ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDot       = itemView.findViewById(R.id.tvDot);
            tvStopName  = itemView.findViewById(R.id.tvStopName);
            tvStopLabel = itemView.findViewById(R.id.tvStopLabel);
            tvDeparture = itemView.findViewById(R.id.tvDeparture);
            tvArrival   = itemView.findViewById(R.id.tvArrival);
        }

        void bind(Schedule schedule) {
            tvStopName.setText(schedule.getStopName());
            tvDeparture.setText(schedule.getDeparture());
            tvArrival.setText("→ " + schedule.getArrival());

            // Label and colour the origin/destination dots distinctively
            if (schedule.isOrigin()) {
                tvStopLabel.setText("Origin");
                tvStopLabel.setTextColor(Color.parseColor("#1BAB7F"));
                tvDot.setBackgroundResource(R.drawable.bg_timeline_dot);
            } else if (schedule.isDestination()) {
                tvStopLabel.setText("Destination");
                tvStopLabel.setTextColor(Color.parseColor("#E53935"));
                tvDot.setBackgroundResource(R.drawable.bg_timeline_dot_red);
            } else {
                tvStopLabel.setText("Stop");
                tvStopLabel.setTextColor(Color.parseColor("#9CA3AF"));
                tvDot.setBackgroundResource(R.drawable.bg_timeline_dot_grey);
            }
        }
    }
}
