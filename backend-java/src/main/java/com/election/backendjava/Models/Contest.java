package com.election.backendjava.Models;

import java.util.*;

public class Contest {
    private String municipalityName;
    private String contestName;
    private final List<Affiliation> affiliations = new ArrayList<>();
    private String partyName;
    private int candidateIdentifier;
    private int validCandidateVotes;
    private int affiliationIdentifier;


    public Contest(String contestId, String partyId, String contestName, String partyName, int candidateIdentifier, int validPartyVotes, int validCandidateVotes, int affiliationIdentifier) {
        this.contestName = contestName;
        this.partyName = partyName;
        this.candidateIdentifier = candidateIdentifier;
        this.validCandidateVotes = validCandidateVotes;
        this.affiliationIdentifier = affiliationIdentifier;
    }

    public Contest(String contestName, String contestId, String partyName) {
        this.contestName = contestName;
        this.partyName = partyName;
    }

    public Contest(String registeredName, String contestName, int validPartyVotes, String electionName, String electionIdentifier, int affiliationIdentifier, int contestIdentifier, int validCandidateVotes, int candidateIdentifier) {
        this.partyName = registeredName;
        this.contestName = contestName;
        this.validCandidateVotes = validCandidateVotes;
        this.affiliationIdentifier = affiliationIdentifier;
        this.candidateIdentifier = candidateIdentifier;
    }

    public Contest() {

    }

    public int getValidCandidateVotes() {
        return validCandidateVotes;
    }

    public int getAffiliationIdentifier() {
        return affiliationIdentifier;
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

    public int getCandidateIdentifier() {
        return candidateIdentifier;
    }

    public String getMunicipalityName() {
        return municipalityName;
    }

    public void setMunicipalityName(String municipalityName) {
        this.municipalityName = municipalityName;
    }

    public void addVotesForCandidateInAffiliation(String partyId, String candidateId, int votes) {
        for (Affiliation affiliation : affiliations) {
            if (affiliation.getId().equals(partyId)) {
                for (Candidate candidate : affiliation.getCandidates()) {
                    if (candidate.getId().equals(candidateId)) {
                        candidate.setVotes(candidate.getVotes() + votes);
                        break;
                    }
                }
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
