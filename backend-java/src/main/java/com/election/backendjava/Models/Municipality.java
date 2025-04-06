package com.election.backendjava.Models;

import java.util.Map;

public class Municipality {

    private String contestId;
    private String partyName;
    private String candidateId;
    private Map<String, Integer> votesPerLevel; // This stores votes for different levels (municipal, province, etc.)

    // Constructor
    public Municipality(String contestId, String partyName, String candidateId, Map<String, Integer> votesPerLevel) {
        this.contestId = contestId;
        this.partyName = partyName;
        this.candidateId = candidateId;
        this.votesPerLevel = votesPerLevel;
    }

    // Getter for contestId
    public String getContestId() {
        return contestId;
    }

    // Getter for partyName
    public String getPartyName() {
        return partyName;
    }

    // Getter for candidateId
    public String getCandidateId() {
        return candidateId;
    }

    // Getter for votes per level (this would return the total votes for a specific level)
    public int getVotesForLevel(String level) {
        // If the level exists in the map, return the votes, else return 0
        return votesPerLevel.getOrDefault(level, 0);
    }
}
