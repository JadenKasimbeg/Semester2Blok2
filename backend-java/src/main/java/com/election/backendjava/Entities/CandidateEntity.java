package com.election.backendjava.Entities;

import jakarta.persistence.*;

@Entity
@Table(name = "candidates")
public class CandidateEntity {

    @Id
    private String id;

    private String firstName;

    private String lastName;

    private int votes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affiliation_id")
    private AffiliationEntity affiliation;

    // Constructors
    public CandidateEntity() {}

    public CandidateEntity(String id, String firstName, String lastName, int votes, AffiliationEntity affiliation) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.votes = votes;
        this.affiliation = affiliation;
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getVotes() {
        return votes;
    }

    public void setVotes(int votes) {
        this.votes = votes;
    }

    public AffiliationEntity getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(AffiliationEntity affiliation) {
        this.affiliation = affiliation;
    }
}
