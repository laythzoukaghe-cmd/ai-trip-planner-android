package com.example.aitripplanner;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    Context context;
    List<TripModel> tripList;
    OnTripDeletedListener deleteListener;

    public interface OnTripDeletedListener {
        void onDeleted();
    }

    public TripAdapter(Context context, List<TripModel> tripList, OnTripDeletedListener listener) {
        this.context = context;
        this.tripList = tripList;
        this.deleteListener = listener;
    }

    @Override
    public TripViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TripViewHolder holder, int position) {
        TripModel trip = tripList.get(position);

        holder.tvDestination.setText("✈️ " + trip.getDestination());
        holder.tvDaysBudget.setText(trip.getDays() + " days • " + trip.getBudget());

        // Bouton View → Dialog avec l'itinéraire complet
        holder.btnView.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("✈️ " + trip.getDestination())
                    .setMessage(trip.getItinerary())
                    .setPositiveButton("Close", null)
                    .show();
        });

        // Bouton Delete → Dialog de confirmation
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Trip")
                    .setMessage("Delete trip to " + trip.getDestination() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        io.realm.Realm realm = io.realm.Realm.getDefaultInstance();
                        realm.executeTransaction(r -> {
                            TripModel toDelete = r.where(TripModel.class)
                                    .equalTo("id", trip.getId())
                                    .findFirst();
                            if (toDelete != null) toDelete.deleteFromRealm();
                        });
                        realm.close();
                        deleteListener.onDeleted();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvDaysBudget;
        Button btnView, btnDelete;

        public TripViewHolder(View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDaysBudget = itemView.findViewById(R.id.tvDaysBudget);
            btnView = itemView.findViewById(R.id.btnView);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}