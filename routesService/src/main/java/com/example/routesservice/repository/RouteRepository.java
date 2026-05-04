package com.example.routesservice.repository;

import com.example.routesservice.domain.Route;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {

    @EntityGraph(attributePaths = "stops")
    List<Route> findAll();
}
