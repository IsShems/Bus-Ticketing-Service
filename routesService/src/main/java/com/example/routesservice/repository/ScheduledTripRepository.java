package com.example.routesservice.repository;

import com.example.routesservice.domain.ScheduledTrip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduledTripRepository extends JpaRepository<ScheduledTrip, Long> {

    @Override
    @EntityGraph(attributePaths = {"route", "route.stops"})
    List<ScheduledTrip> findAll();

    @EntityGraph(attributePaths = {"route", "route.stops"})
    @Query("""
            select distinct t
            from ScheduledTrip t
            join t.route r
            where (:fromDeparture is null or t.departureTime >= :fromDeparture)
              and (:toDeparture is null or t.departureTime <= :toDeparture)
              and (:fromStation is null or exists (
                    select 1 from Stop s1
                    where s1.route = r
                      and s1.stopOrder = (
                            select min(s2.stopOrder) from Stop s2 where s2.route = r
                      )
                      and lower(s1.station) = lower(:fromStation)
              ))
              and (:toStation is null or exists (
                    select 1 from Stop s3
                    where s3.route = r
                      and s3.stopOrder = (
                            select max(s4.stopOrder) from Stop s4 where s4.route = r
                      )
                      and lower(s3.station) = lower(:toStation)
              ))
            """)
    List<ScheduledTrip> searchTrips(
            @Param("fromStation") String fromStation,
            @Param("toStation") String toStation,
            @Param("fromDeparture") LocalDateTime fromDeparture,
            @Param("toDeparture") LocalDateTime toDeparture
    );
}
