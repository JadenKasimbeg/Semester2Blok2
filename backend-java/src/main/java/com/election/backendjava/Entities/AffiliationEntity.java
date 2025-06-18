package com.election.backendjava.Entities;

import jakarta.persistence.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "affiliations")
public class AffiliationEntity {

    @Id
    private String id;

    private String registeredName;

    @OneToMany(mappedBy = "affiliation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CandidateEntity> candidates;

    // Constructors
    public AffiliationEntity() {}

    public AffiliationEntity(String id, String registeredName) {
        this.id = id;
        this.registeredName = registeredName;
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRegisteredName() {
        return registeredName;
    }

    public void setRegisteredName(String registeredName) {
        this.registeredName = registeredName;
    }

    public List<CandidateEntity> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<CandidateEntity> candidates) {
        this.candidates = candidates;
    }

    @ElementCollection
    @CollectionTable(name = "votes_per_level", joinColumns = @JoinColumn(name = "affiliation_id"))
    @MapKeyColumn(name = "level")
    @Column(name = "votes")
    private Map<String, Integer> votesPerLevel = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "votes_per_year", joinColumns = @JoinColumn(name = "affiliation_id"))
    @MapKeyColumn(name = "vote_year")
    @Column(name = "votes")
    private Map<Integer, Integer> votesPerYear = new HashMap<>();

    public Map<String, Integer> getVotesPerLevel() {
        return votesPerLevel;
    }

    public void setVotesPerLevel(Map<String, Integer> votesPerLevel) {
        this.votesPerLevel = votesPerLevel;
    }

    public Map<Integer, Integer> getVotesPerYear() {
        return votesPerYear;
    }

    public void setVotesPerYear(Map<Integer, Integer> votesPerYear) {
        this.votesPerYear = votesPerYear;
    }

}
