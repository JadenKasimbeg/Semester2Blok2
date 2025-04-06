package com.election.backendjava.Models;

import java.util.*;

public class Affiliation {
    private String partyId;
    private String registeredName;
    private Map<String, Integer> votesPerLevel = new HashMap<>();
    private List<Candidate> candidates = new ArrayList<>();
    private Set<String> contestIds = new HashSet<>(); // Store contest IDs
    private Map<String, Integer> candidateVotes = new HashMap<>(); // Candidate votes
    public Affiliation(String partyId, String registeredName) {
        this.partyId = partyId;
        this.registeredName = registeredName;
    }

    public void addVotes(String level, int votes) {
        votesPerLevel.put(level, votesPerLevel.getOrDefault(level, 0) + votes);
    }

    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);

    public void addCandidateVotes(String candidateId, int votes) {
        candidateVotes.put(candidateId, candidateVotes.getOrDefault(candidateId, 0) + votes);
    }

    public void addContest(String contestId) {
        contestIds.add(contestId);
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

    public Set<String> getContestIds() {
        return contestIds;
    }

    public Map<String, Integer> getCandidateVotes() {
        return candidateVotes;
    }
}
