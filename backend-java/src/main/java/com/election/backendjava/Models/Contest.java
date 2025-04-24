package com.election.backendjava.Models;

import java.util.*;

public class Contest {
    private String contestId;
    private String partyId;
    private String contestName;
    private final List<Affiliation> affiliations = new ArrayList<>();
    private String partyName;
    private String candidateId;
    private int validPartyVotes;
    private int validCandidateVotes;
    private int affiliationIdentifier;


    public Contest(String contestId, String partyId, String contestName, String partyName, String candidateId, int validPartyVotes, int validCandidateVotes, int affiliationIdentifier) {
        this.contestId = contestId;
        this.partyId = partyId;
        this.contestName = contestName;
        this.partyName = partyName;
        this.candidateId = candidateId;
        this.validPartyVotes = validPartyVotes;
        this.validCandidateVotes = validCandidateVotes;
        this.affiliationIdentifier = affiliationIdentifier;
    }

    public Contest(String contestName, String contestId, String partyName) {
        this.contestName = contestName;
        this.contestId = contestId;
        this.partyName = partyName;
    }

    public Contest(String registeredName, String contestName, int validPartyVotes, String electionName, String electionIdentifier, int affiliationIdentifier, int contestIdentifier, int validCandidateVotes, int candidateIdentifier) {
        this.partyName = registeredName;
        this.contestName = contestName;
        this.validPartyVotes = validPartyVotes;
        this.validCandidateVotes = validCandidateVotes;
        this.affiliationIdentifier = affiliationIdentifier;
        this.contestId = String.valueOf(contestIdentifier);
        this.candidateId = String.valueOf(candidateIdentifier);
    }

    public Contest() {

    }


    public void setContestId(String contestId) {
        this.contestId = contestId;
    }

    public void setPartyId(String partyId) {
        this.partyId = partyId;
    }

    public void setContestName(String contestName) {
        this.contestName = contestName;
    }

    public int getValidPartyVotes() {
        return validPartyVotes;
    }

    public void setValidPartyVotes(int validPartyVotes) {
        this.validPartyVotes = validPartyVotes;
    }

    public int getValidCandidateVotes() {
        return validCandidateVotes;
    }

    public void setValidCandidateVotes(int validCandidateVotes) {
        this.validCandidateVotes = validCandidateVotes;
    }

    public int getAffiliationIdentifier() {
        return affiliationIdentifier;
    }

    public void setAffiliationIdentifier(int affiliationIdentifier) {
        this.affiliationIdentifier = affiliationIdentifier;
    }

    public String getPartyId() {
        return partyId;
    }

    public String getContestId() {
        return contestId;
    }

    public String getContestName() {
        return contestName;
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
