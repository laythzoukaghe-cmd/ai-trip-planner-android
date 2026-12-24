package com.example.aitripplanner;

import android.content.SharedPreferences;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import io.realm.Realm;
import java.util.UUID;

public class ResultFragment extends Fragment {

    TextView tvDestinationTitle, tvTripInfo, tvItinerary;
    Button btnSave;
    Realm realm;

    String destination, days, budget, itinerary;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_result, container, false);

        realm = Realm.getDefaultInstance();

        tvDestinationTitle = view.findViewById(R.id.tvDestinationTitle);
        tvTripInfo = view.findViewById(R.id.tvTripInfo);
        tvItinerary = view.findViewById(R.id.tvItinerary);
        btnSave = view.findViewById(R.id.btnSave);

        // Récupère les données envoyées depuis HomeFragment
        Bundle args = getArguments();
        if (args != null) {
            destination = args.getString("destination");
            days = args.getString("days");
            budget = args.getString("budget");
            itinerary = args.getString("itinerary");

            tvDestinationTitle.setText("✈️ " + destination);
            tvTripInfo.setText(days + " days • Budget: " + budget);
            tvItinerary.setText(itinerary);
        }

        btnSave.setOnClickListener(v -> saveTrip());

        return view;
    }

    private void saveTrip() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("TripPrefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("loggedInEmail", "");

        realm.executeTransaction(r -> {
            TripModel trip = r.createObject(TripModel.class, UUID.randomUUID().toString());
            trip.setDestination(destination);
            trip.setDays(Integer.parseInt(days));
            trip.setBudget(budget);
            trip.setItinerary(itinerary);
            trip.setUserEmail(userEmail);
        });

        Toast.makeText(getContext(), "Trip saved! 🎉", Toast.LENGTH_SHORT).show();
        btnSave.setEnabled(false);
        btnSave.setText("✅ Saved");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        realm.close();
    }
}