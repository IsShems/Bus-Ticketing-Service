package com.example.routesservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "stops",
        indexes = {
                @Index(name = "idx_stops_route_id", columnList = "route_id"),
                @Index(name = "idx_stops_station", columnList = "station")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_stops_route_order", columnNames = {"route_id", "stop_order"})
        }
)
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false)
    private String station;

    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    @Column(name = "arrival_offset_minutes", nullable = false)
    private Long arrivalOffsetMinutes;

    public Duration getArrivalOffset() {
        return Duration.ofMinutes(arrivalOffsetMinutes);
    }

    public void setArrivalOffset(Duration offset) {
        this.arrivalOffsetMinutes = offset.toMinutes();
    }
}
