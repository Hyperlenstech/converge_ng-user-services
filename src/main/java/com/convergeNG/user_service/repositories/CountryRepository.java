package com.convergeNG.user_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.convergeNG.user_service.models.Country;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

}
