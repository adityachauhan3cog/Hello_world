package com.example.demo.dto;

import lombok.*;

import java.time.LocalDateTime;

import jakarta.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlightRequestDto {
    
    @NotBlank
    private String flightNumber;

    @NotBlank
    private String airlineName;

    @NotBlank
    private String source;

    @NotBlank
    private String destination;

    @NotNull
    private LocalDateTime departureTime;

    @NotNull
    private LocalDateTime arrivalTime;

    @Positive
    private Double fare;

    @Positive
    private Integer availableSeats;

    private Boolean layoverAvailable;

    private String layoverLocation;

    private Integer layoverDurationMinutes;


}
