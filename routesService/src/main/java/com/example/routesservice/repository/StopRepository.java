package com.example.routesservice.repository;

import com.example.routesservice.domain.Stop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StopRepository extends JpaRepository<Stop, Long> {

    List<Stop> findByRouteIdOrderByStopOrderAsc(Long routeId);

    @Query("select distinct s.station from Stop s order by s.station asc")
    List<String> findDistinctStations();
}
