package com.example.aitripplanner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HomeFragment extends Fragment {

    TextInputEditText etDestination, etDays, etBudget;
    Button btnGenerate;
    ProgressBar progressBar;

    // 🔑 Remplace par ta vraie clé Gemini API
    private static final String API_KEY = "Bearer YOUR_GROQ_API_KEY";
    private static final String API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        etDestination = view.findViewById(R.id.etDestination);
        etDays = view.findViewById(R.id.etDays);
        etBudget = view.findViewById(R.id.etBudget);
        btnGenerate = view.findViewById(R.id.btnGenerate);
        progressBar = view.findViewById(R.id.progressBar);

        btnGenerate.setOnClickListener(v -> generateItinerary());

        return view;
    }

    private void generateItinerary() {
        String destination = etDestination.getText().toString().trim();
        String days = etDays.getText().toString().trim();
        String budget = etBudget.getText().toString().trim();

        if (destination.isEmpty() || days.isEmpty() || budget.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGenerate.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        String prompt = "Create a detailed day-by-day travel itinerary for " + destination +
                " for " + days + " days with a budget of " + budget +
                ". Format each day clearly with Day 1, Day 2, etc. Include activities, food recommendations, and estimated costs.";

        try {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .build();

            // Construction du body Groq (format OpenAI)
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);

            JSONArray messages = new JSONArray();
            messages.put(message);

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "llama-3.3-70b-versatile");
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", 2048);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    requestBody.toString()
            );

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    requireActivity().runOnUiThread(() -> {
                        btnGenerate.setEnabled(true);
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(getContext(), "Network error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body().string();
                    android.util.Log.d("GROQ_RESPONSE", responseBody);

                    requireActivity().runOnUiThread(() -> {
                        btnGenerate.setEnabled(true);
                        progressBar.setVisibility(View.GONE);
                        try {
                            if (!response.isSuccessful()) {
                                Toast.makeText(getContext(), "API Error: " + responseBody, Toast.LENGTH_LONG).show();
                                return;
                            }

                            JSONObject jsonResponse = new JSONObject(responseBody);
                            String itinerary = jsonResponse
                                    .getJSONArray("choices")
                                    .getJSONObject(0)
                                    .getJSONObject("message")
                                    .getString("content");

                            // Navigue vers ResultFragment
                            ResultFragment resultFragment = new ResultFragment();
                            Bundle bundle = new Bundle();
                            bundle.putString("destination", destination);
                            bundle.putString("days", days);
                            bundle.putString("budget", budget);
                            bundle.putString("itinerary", itinerary);
                            resultFragment.setArguments(bundle);

                            ((MainActivity) requireActivity()).loadFragment(resultFragment);

                        } catch (Exception e) {
                            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            android.util.Log.e("GROQ_ERROR", e.getMessage());
                        }
                    });
                }
            });

        } catch (Exception e) {
            btnGenerate.setEnabled(true);
            progressBar.setVisibility(View.GONE);
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}