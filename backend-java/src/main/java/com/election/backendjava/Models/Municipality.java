package com.election.backendjava.Models;

public class Municipality {
    private int municipalityId;
    private int partyId;
    private int totalVotes;
    private String candidateName;


    public Municipality(int municipalityId, int partyId, int totalVotes, String candidateName) {
        this.municipalityId = municipalityId;
        this.partyId = partyId;
        this.totalVotes = totalVotes;
        this.candidateName = candidateName;
    }

    public int getMunicipalityId() {
        return municipalityId;
    }

    public int getPartyId() {
        return partyId;
    }

    public int getTotalVotes() {
        return totalVotes;
    }

    public String getCandidateName() {
        return candidateName;
    }
}




