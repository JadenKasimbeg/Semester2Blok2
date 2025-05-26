package com.election.backendjava.Models;

import java.util.*;

public class Affiliation {
    private String partyId;
    private String registeredName;
    private Map<String, Integer> votesPerLevel = new HashMap<>();
    private List<Candidate> candidates = new ArrayList<>();
    private final Map<String, Map<String, Integer>> candidateVotesPerLevel = new HashMap<>();
    private final Map<Integer, Integer> votesPerYear = new HashMap<>();
    private Map<String, Integer> candidateVotes = new HashMap<>();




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

    public void addVotesForCandidate(String candidateId, int votes) {
        candidateVotes.put(candidateId, candidateVotes.getOrDefault(candidateId, 0) + votes);
    }
    public int getMunicipalVotes() {
        return votesPerLevel.getOrDefault("municipal", 0);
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

    public Map<String, Map<String, Integer>> getCandidateVotesPerLevel() {
        return candidateVotesPerLevel;
    }

    public String getId() {
        return this.partyId;
    }

    public Map<String, Integer> getCandidateVotes() {
        return candidateVotes;
    }

    public void addVotesForYear(int year, int votes) {
//        System.out.println("✅ Added " + votes + " votes to year " + year + " for partyId=" + this.partyId);
        votesPerYear.merge(year, votes, Integer::sum);
    }

    public Map<Integer, Integer> getVotesPerYear() {
        return votesPerYear;
    }




}
