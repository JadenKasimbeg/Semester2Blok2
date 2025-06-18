package com.election.backendjava.Models;
import com.election.backendjava.Entities.AffiliationEntity;


import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "constituency")
public class Constituency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    private  String electionCategory;
    private  String registeredName;
    private  String contestName;
    private  int validPartyVotes;
    private  String electionName;
    private  String electionIdentifier;

    @ManyToOne
    @JoinColumn(name = "affiliation_id", referencedColumnName = "id")
    private AffiliationEntity affiliation;

    private  int contestIdentifier;
    private  int validCandidateVotes;
    private  String ElectionDate;
    private  int candidateIdentifier;


    public Constituency() {}

    public Constituency(String electionCategory,
                        String registeredName,
                        String contestName,
                        int validPartyVotes,
                        String electionName,
                        String electionIdentifier,
                        AffiliationEntity affiliation,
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
        this.affiliation = affiliation;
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

    public AffiliationEntity getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(AffiliationEntity affiliation) {
        this.affiliation = affiliation;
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
