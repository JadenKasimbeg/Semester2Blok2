package com.election.backendjava.Models;


public class Candidate {
    private String id;
    private String firstName;
    private String lastName;
    private String partyId;
    private int votes;

    public Candidate(String id, String firstName, String lastName, String partyId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.partyId = partyId;
        this.votes = 0;
    }

    public Candidate(String id, String firstName, String lastName, int votes) {
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPartyId() {
        return partyId;
    }

    public int getVotes() {
        return votes;
    }

    // Setters
    public void setVotes(int votes) {
        this.votes = votes;
    }

    // Convenience method
    public String getFullName() {
        return firstName + " " + lastName.charAt(0) + ".";
    }
}

