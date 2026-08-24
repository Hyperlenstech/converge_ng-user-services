package com.convergeNG.user_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.convergeNG.user_service.entity.State;

@Repository
public interface StateRepository extends JpaRepository<State, Long> {

}
