package com.example.aitripplanner;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class TripModel extends RealmObject {

    @PrimaryKey
    private String id;
    private String destination;
    private int days;
    private String budget;
    private String itinerary;
    private String userEmail;

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }

    public String getBudget() { return budget; }
    public void setBudget(String budget) { this.budget = budget; }

    public String getItinerary() { return itinerary; }
    public void setItinerary(String itinerary) { this.itinerary = itinerary; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
}