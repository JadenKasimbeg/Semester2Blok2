package com.election.backendjava.Models;

import java.util.*;

public class Contest {
    private String contestId;
    private String partyId;
    private String name;
    private List<Affiliation> affiliations = new ArrayList<>();
    private String partyName;
    private String candidateId;
    private Map<String, Integer> votesPerLevel;

    public Contest(String contestId, String name, String partyId) {
        this.contestId = contestId;
        this.name = name;
        this.votesPerLevel = new HashMap<>();
        this.partyId = partyId;
    }

    public String getPartyId() {
        return partyId;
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
    public void addVotesForCandidateInAffiliation(String partyId, String candidateId, int votes) {
        for (Affiliation affiliation : affiliations) {
            if (affiliation.getId().equals(partyId)) {
                // Iterate over the candidates in this affiliation
                for (Candidate candidate : affiliation.getCandidates()) {
                    if (candidate.getId().equals(candidateId)) {
                        candidate.setVotes(candidate.getVotes() + votes);  // Add votes to the candidate
                        break;
                    }
                }
                break;  // Exit after finding the matching partyId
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
