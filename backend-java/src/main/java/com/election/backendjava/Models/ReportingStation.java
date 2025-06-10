package com.election.backendjava.Models;

public class ReportingStation {
    private String stationId;
    private String partyId;
    private String stationName;
    private String zipcode;
    private String partyName;
    private int votes;
    private String municipality;
    private String electionId;


    public ReportingStation(String stationId, String partyId, String stationName, String zipcode, String partyName, int votes, String municipality, String electionId) {
        this.stationId = stationId;
        this.partyId = partyId;
        this.stationName = stationName;
        this.zipcode = zipcode;
        this.partyName = partyName;
        this.votes = votes;
        this.municipality = municipality;
        this.electionId = electionId;
    }

    public String getStationId() {
        return stationId;
    }

    public String getStationName() { return stationName; }

    public String getZipcode() {
        return zipcode;
    }

    public String getPartyId() {
        return partyId;
    }

    public String getPartyName() {
        return partyName;
    }

    public int getVotes() { return votes; }

    public String getmunicipality() { return municipality; }

    public String getElectionId() { return electionId; }

    public void setVotes(int votes) {
        this.votes = votes;
    }

    @Override
    public String toString() {
        return
                "stationId='" + stationId + ", " +
                "partyId='" + partyId + ", " +
                "stationName='" + stationName + ", " +
                "zipCode='" + zipcode + ", " +
                "partyName='" + partyName + ", " +
                "validVotes=" + votes + ", " +
                "municipality='" + municipality + ", " +
                "electionId'" + electionId;
    }
}


