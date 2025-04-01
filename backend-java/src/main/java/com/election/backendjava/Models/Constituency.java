package com.election.backendjava.Models;

import java.util.Date;

public class Constituency {
    private String electionCatogery;
    private String registeredName;
    private String contestName;
    private int validPartyVotes;
    private String electionName;
    private int electionIdentifier;
    private int affiliationIdentifier;
    private int contestIdentifier;
    private int validCandidateVotes;
    private Date ElectionDate;
    private int candidateIdentifier;


    public Constituency(String electionCatogery,
                        String registeredName,
                        String contestName,
                        int validPartyVotes,
                        String electionName,
                        int electionIdentifier,
                        int affiliationIdentifier,
                        int contestIdentifier,
                        int validCandidateVotes,
                        Date electionDate,
                        int candidateIdentifier) {
        this.electionCatogery = electionCatogery;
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

    public String getElectionCatogery() {
        return electionCatogery;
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

    public String getElectionName() {
        return electionName;
    }

    public int getElectionIdentifier() {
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

    public Date getElectionDate() {
        return ElectionDate;
    }

    public int getCandidateIdentifier() {
        return candidateIdentifier;
    }
}
