package com.election.backendjava.Models;

import java.util.*;

public class Contest {
    private String contestId;
    private String name;
    private List<Affiliation> affiliations = new ArrayList<>();
    private String partyName;
    private String candidateId;
    private Map<String, Integer> votesPerLevel;

    public Contest(String contestId, String name) {
        this.contestId = contestId;
        this.name = name;
        this.votesPerLevel = new HashMap<>();
    }

    public String getContestId() {
        return contestId;
    }

    public String getName() {
        return name;
    }

    public String getPartyName() {
        return partyName;
    }

    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public void addVotesForLevel(String level, int votes) {
        votesPerLevel.put(level, votesPerLevel.getOrDefault(level, 0) + votes);
    }

    public int getVotesForLevel(String level) {
        return votesPerLevel.getOrDefault(level, 0);
    }

    // Add votes for a party
    public void addVotesForParty(String partyId, int votes) {
        for (Affiliation affiliation : affiliations) {
            if (affiliation.getPartyId().equals(partyId)) {
                affiliation.addVotesForCandidate(partyId, votes); // Update votes for the party
                break;
            }
        }
    }

    public void addAffiliation(Affiliation affiliation) {
        affiliations.add(affiliation);
    }

    public List<Affiliation> getAffiliations() {
        return affiliations;
    }
}
