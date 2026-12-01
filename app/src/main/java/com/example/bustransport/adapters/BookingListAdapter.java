package com.example.bustransport.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustransport.R;
import com.example.bustransport.models.Booking;

import java.util.List;

/**
 * BookingListAdapter can work in two modes:
 *  - MODE_FULL: renders item_booking.xml (My Bookings screen — vertical list)
 *  - MODE_HISTORY: renders item_history.xml (Dashboard history — horizontal carousel)
 */
public class BookingListAdapter extends RecyclerView.Adapter<BookingListAdapter.BookingViewHolder> {

    public static final int MODE_FULL    = 0;
    public static final int MODE_HISTORY = 1;

    private final List<Booking> bookings;
    private final int mode;

    public BookingListAdapter(List<Booking> bookings, int mode) {
        this.bookings = bookings;
        this.mode     = mode;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (mode == MODE_HISTORY)
                ? R.layout.item_history
                : R.layout.item_booking;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new BookingViewHolder(view, mode);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(bookings.get(position));
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    // -------------------------------------------------------------------------
    // ViewHolder — handles both layout modes with null-safe field access
    // -------------------------------------------------------------------------
    static class BookingViewHolder extends RecyclerView.ViewHolder {

        private final int mode;

        // Full-mode views
        private TextView tvBookingRouteChip, tvBookingRouteName, tvBookingStatus;
        private TextView tvBookingOrigin, tvBookingDestination;
        private TextView tvBookingTime, tvBookingDate, tvBookingFare;
        private TextView tvPassengerName, tvTripType;

        // History-mode views
        private TextView tvHistoryIcon, tvHistoryFare, tvHistoryRoute, tvHistoryStatus;

        BookingViewHolder(@NonNull View itemView, int mode) {
            super(itemView);
            this.mode = mode;

            if (mode == MODE_HISTORY) {
                tvHistoryIcon   = itemView.findViewById(R.id.tvHistoryIcon);
                tvHistoryFare   = itemView.findViewById(R.id.tvHistoryFare);
                tvHistoryRoute  = itemView.findViewById(R.id.tvHistoryRoute);
                tvHistoryStatus = itemView.findViewById(R.id.tvHistoryStatus);
            } else {
                tvBookingRouteChip   = itemView.findViewById(R.id.tvBookingRouteChip);
                tvBookingRouteName   = itemView.findViewById(R.id.tvBookingRouteName);
                tvBookingStatus      = itemView.findViewById(R.id.tvBookingStatus);
                tvBookingOrigin      = itemView.findViewById(R.id.tvBookingOrigin);
                tvBookingDestination = itemView.findViewById(R.id.tvBookingDestination);
                tvBookingTime        = itemView.findViewById(R.id.tvBookingTime);
                tvBookingDate        = itemView.findViewById(R.id.tvBookingDate);
                tvBookingFare        = itemView.findViewById(R.id.tvBookingFare);
                tvPassengerName      = itemView.findViewById(R.id.tvPassengerName);
                tvTripType           = itemView.findViewById(R.id.tvTripType);
            }
        }

        void bind(Booking booking) {
            if (mode == MODE_HISTORY) {
                bindHistory(booking);
            } else {
                bindFull(booking);
            }
        }

        // Populates the compact history card
        private void bindHistory(Booking booking) {
            if (tvHistoryIcon != null)   tvHistoryIcon.setText(emojiForRoute(booking.getRouteNumber()));
            if (tvHistoryFare != null)   tvHistoryFare.setText(booking.getFare());
            if (tvHistoryRoute != null)  tvHistoryRoute.setText(booking.getRouteName());
            if (tvHistoryStatus != null) {
                tvHistoryStatus.setText(booking.getStatus());
                applyStatusStyle(tvHistoryStatus, booking.getStatus(), true);
            }
        }

        // Populates the full booking card
        private void bindFull(Booking booking) {
            if (tvBookingRouteChip != null)   tvBookingRouteChip.setText(booking.getRouteNumber());
            if (tvBookingRouteName != null)   tvBookingRouteName.setText(booking.getRouteName());
            if (tvBookingOrigin != null)      tvBookingOrigin.setText(booking.getOrigin());
            if (tvBookingDestination != null) tvBookingDestination.setText(booking.getDestination());
            if (tvBookingTime != null)        tvBookingTime.setText(booking.getDepartureTime());
            if (tvBookingDate != null)        tvBookingDate.setText(booking.getDate());
            if (tvBookingFare != null)        tvBookingFare.setText(booking.getFare());
            if (tvPassengerName != null)      tvPassengerName.setText("👤 " + booking.getPassengerName());
            if (tvTripType != null)           tvTripType.setText(booking.getTripType());

            if (tvBookingStatus != null) {
                tvBookingStatus.setText(booking.getStatus());
                applyStatusStyle(tvBookingStatus, booking.getStatus(), false);
            }
        }

        /**
         * Colours the status chip based on confirmed/pending.
         * @param compact true → smaller text for the history card.
         */
        private void applyStatusStyle(TextView tv, String status, boolean compact) {
            if (Booking.STATUS_CONFIRMED.equals(status)) {
                tv.setBackgroundResource(R.drawable.bg_status_confirmed);
                tv.setTextColor(Color.parseColor("#1BAB7F"));
            } else {
                tv.setBackgroundResource(R.drawable.bg_status_pending);
                tv.setTextColor(Color.parseColor("#FF8F00"));
            }
        }

        /** Returns a transport emoji for well-known route number prefixes. */
        private String emojiForRoute(String routeNumber) {
            if (routeNumber == null) return "🚌";
            if (routeNumber.startsWith("T"))  return "🚆";
            if (routeNumber.startsWith("TX")) return "🚕";
            return "🚌";
        }
    }
}
