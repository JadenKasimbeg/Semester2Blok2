package com.election.backendjava.Models;

import java.util.*;

public class Affiliation {
    private String partyId;
    private String registeredName;
    private Map<String, Integer> votesPerLevel = new HashMap<>();
    private List<Candidate> candidates = new ArrayList<>();


    public Affiliation(String partyId, String registeredName) {
        this.partyId = partyId;
        this.registeredName = registeredName;
    }

    public void addVotes(String level, int votes) {
        votesPerLevel.put(level, votesPerLevel.getOrDefault(level, 0) + votes);
    }

    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);
    }

    public Map<String, Integer> getVotesPerLevel() {
        return votesPerLevel;
    }

    public String getRegisteredName() {
        return registeredName;
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public String getId() {
        return this.partyId;
    }

}
