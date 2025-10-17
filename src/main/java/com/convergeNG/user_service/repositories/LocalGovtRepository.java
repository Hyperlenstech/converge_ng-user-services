package com.convergeNG.user_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.convergeNG.user_service.models.LocalGovt;

@Repository
public interface LocalGovtRepository extends JpaRepository<LocalGovt, Long> {

}
