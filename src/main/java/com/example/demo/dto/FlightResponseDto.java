package com.example.demo.dto;

import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlightResponseDto {

    private Long flightId;

    private String flightNumber;

    private String airlineName;

    private String source;

    private String destination;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private Integer durationMinutes;

    private Double fare;

    private Integer availableSeats;

    private Boolean layoverAvailable;

    private String layoverLocation;

    private Integer layoverDurationMinutes;
}
