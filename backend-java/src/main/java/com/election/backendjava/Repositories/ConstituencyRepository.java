package com.election.backendjava.Repositories;

import com.election.backendjava.Models.Constituency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConstituencyRepository extends JpaRepository<Constituency, Long> {
    List<Constituency> getByContestName(String contestName);
}
