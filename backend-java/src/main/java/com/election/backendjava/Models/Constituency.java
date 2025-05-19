package com.election.backendjava.Models;

import java.util.Date;

public class Constituency {
    private final String electionCategory;
    private final String registeredName;
    private final String contestName;
    private  int validPartyVotes;
    private final String electionName;
    private final String electionIdentifier;
    private final int affiliationIdentifier;
    private final int contestIdentifier;
    private final int validCandidateVotes;
    private final String ElectionDate;
    private final int candidateIdentifier;


    public Constituency(String electionCategory,
                        String registeredName,
                        String contestName,
                        int validPartyVotes,
                        String electionName,
                        String electionIdentifier,
                        int affiliationIdentifier,
                        int contestIdentifier,
                        int validCandidateVotes,
                        String electionDate,
                        int candidateIdentifier) {
        this.electionCategory = electionCategory;
        this.registeredName = registeredName;
        this.contestName = contestName;
        this.validPartyVotes = validPartyVotes;
        this.electionName = electionName;
        this.electionIdentifier = electionIdentifier;
        this.affiliationIdentifier = affiliationIdentifier;
        this.contestIdentifier = contestIdentifier;
        this.validCandidateVotes = validCandidateVotes;
        ElectionDate = electionDate;
        this.candidateIdentifier = candidateIdentifier;
    }

    public String getElectionCategory() {
        return electionCategory;
    }

    public String getRegisteredName() {
        return registeredName;
    }

    public String getContestName() {
        return contestName;
    }

    public int getValidPartyVotes() {
        return validPartyVotes;
    }

    public void setValidPartyVotes(int validPartyVotes) {
        this.validPartyVotes = validPartyVotes;
    }

    public String getElectionName() {
        return electionName;
    }

    public String getElectionIdentifier() {
        return electionIdentifier;
    }

    public int getAffiliationIdentifier() {
        return affiliationIdentifier;
    }


    public int getContestIdentifier() {
        return contestIdentifier;
    }

    public int getValidCandidateVotes() {
        return validCandidateVotes;
    }

    public String getElectionDate() {
        return ElectionDate;
    }

    public int getCandidateIdentifier() {
        return candidateIdentifier;
    }
}
