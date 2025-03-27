package com.election.backendjava.Models;

public class Municipality {
    private String contestId;
    private String partyId;
    private int totalVotes;
    private String candidateName;

    public Municipality(String contestId, String partyId, int totalVotes, String candidateName) {
        this.contestId = contestId;
        this.partyId = partyId;
        this.totalVotes = totalVotes;
        this.candidateName = candidateName;
    }

    public String getContestId() {
        return contestId;
    }

    public String getPartyId() {
        return partyId;
    }

    public int getTotalVotes() {
        return totalVotes;
    }

    public String getCandidateName() {
        return candidateName;
    }
}




