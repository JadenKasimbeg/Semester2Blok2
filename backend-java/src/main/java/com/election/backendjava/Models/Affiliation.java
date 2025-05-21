package com.election.backendjava.Models;

import java.util.*;

public class Affiliation {
    private final String partyId;
    private final String registeredName;
    private final Map<String, Integer> votesPerLevel = new HashMap<>();
    private final List<Candidate> candidates = new ArrayList<>();
    private final Map<Integer, Integer> votesPerYear = new HashMap<>();


    public Affiliation(String partyId, String registeredName) {
        this.partyId = partyId;
        this.registeredName = registeredName;
    }

    public void addVotes(String level, int votes) {
        votesPerLevel.put(level, votesPerLevel.getOrDefault(level, 0) + votes);
    }

    public void addVotesByYear(String date, int votes) {
        if (date != null && date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String year = date.substring(0, 4);
            votesPerLevel.put(year, votesPerLevel.getOrDefault(year, 0) + votes);
        }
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
        return partyId;
    }

    public void addVotesForYear(int year, int votes) {
//        System.out.println("✅ Added " + votes + " votes to year " + year + " for partyId=" + this.partyId);
        votesPerYear.merge(year, votes, Integer::sum);
    }

    public Map<Integer, Integer> getVotesPerYear() {
        return votesPerYear;
    }

}
