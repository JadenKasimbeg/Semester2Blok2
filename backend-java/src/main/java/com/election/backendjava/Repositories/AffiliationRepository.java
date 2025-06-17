package com.election.backendjava.Repositories;

import com.election.backendjava.Entities.AffiliationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliationRepository extends JpaRepository<AffiliationEntity, String> {
}
