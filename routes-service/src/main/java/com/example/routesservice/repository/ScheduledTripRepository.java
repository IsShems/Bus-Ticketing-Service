package com.example.routesservice.repository;

import com.example.routesservice.domain.ScheduledTrip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduledTripRepository extends JpaRepository<ScheduledTrip, Long> {

    @Override
    @EntityGraph(attributePaths = {"route", "route.stops"})
    List<ScheduledTrip> findAll();
}
