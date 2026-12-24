package com.example.aitripplanner;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import io.realm.Realm;

public class SavedTripsFragment extends Fragment {

    RecyclerView recyclerView;
    TextView tvEmpty;
    Realm realm;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved_trips, container, false);

        realm = Realm.getDefaultInstance();
        recyclerView = view.findViewById(R.id.recyclerView);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadTrips();

        return view;
    }

    private void loadTrips() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("TripPrefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("loggedInEmail", "");

        List<TripModel> trips = new ArrayList<>(
                realm.where(TripModel.class)
                        .equalTo("userEmail", userEmail)
                        .findAll()
        );

        if (trips.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            TripAdapter adapter = new TripAdapter(getContext(), trips, this::loadTrips);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        realm.close();
    }
}