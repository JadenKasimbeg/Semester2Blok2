package com.election.backendjava.Models;

import java.util.Map;

public class Candidate {
    private final String id;
    private final String name;
    private final Map<String, Integer> votesPerLevel;


    public void addVotes(String level, int votes) {
        // Add the votes to the specific level
        votesPerLevel.put(level, votesPerLevel.getOrDefault(level, 0) + votes);
    }

    public Candidate(String id, String name, Map<String, Integer> votesPerLevel) {
        this.id = id;
        this.name = name;
        this.votesPerLevel = votesPerLevel;
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Map<String, Integer> getVotesPerLevel() {
        return votesPerLevel;
    }
}
