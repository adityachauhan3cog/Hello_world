package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.FlightRequestDto;
import com.example.demo.dto.FlightResponseDto;
import com.example.demo.dto.FlightSearchRequestDto;
import com.example.demo.entity.Flight;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.repository.FlightRepository;
import lombok.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    // CREATE FLIGHT
    public FlightResponseDto createFlight(
            FlightRequestDto requestDto) {

        validateFlight(requestDto);

        long duration = Duration.between(
                requestDto.getDepartureTime(),
                requestDto.getArrivalTime()
        ).toMinutes();

        Flight flight = Flight.builder()
                .flightNumber(requestDto.getFlightNumber())
                .airlineName(requestDto.getAirlineName())
                .source(requestDto.getSource())
                .destination(requestDto.getDestination())
                .departureTime(requestDto.getDepartureTime())
                .arrivalTime(requestDto.getArrivalTime())
                .durationMinutes((int) duration)
                .layoverAvailable(requestDto.getLayoverAvailable())
                .layoverLocation(requestDto.getLayoverLocation())
                .layoverDurationMinutes(
                        requestDto.getLayoverDurationMinutes())
                .fare(requestDto.getFare())
                .availableSeats(requestDto.getAvailableSeats())
                .build();

        Flight savedFlight =
                flightRepository.save(flight);

        return convertToResponseDto(savedFlight);
    }

    // GET ALL FLIGHTS
    public List<FlightResponseDto> getAllFlights() {

        return flightRepository.findAll()
                .stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    // GET FLIGHT BY ID
    public FlightResponseDto getFlightById(
            Long flightId) {

        Flight flight = flightRepository
                .findById(flightId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with id : "
                                        + flightId));

        return convertToResponseDto(flight);
    }

    // UPDATE FLIGHT
    public FlightResponseDto updateFlight(
            Long flightId,
            FlightRequestDto requestDto) {

        validateFlight(requestDto);

        Flight flight = flightRepository
                .findById(flightId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with id : "
                                        + flightId));

        long duration = Duration.between(
                requestDto.getDepartureTime(),
                requestDto.getArrivalTime()
        ).toMinutes();

        flight.setFlightNumber(
                requestDto.getFlightNumber());

        flight.setAirlineName(
                requestDto.getAirlineName());

        flight.setSource(
                requestDto.getSource());

        flight.setDestination(
                requestDto.getDestination());

        flight.setDepartureTime(
                requestDto.getDepartureTime());

        flight.setArrivalTime(
                requestDto.getArrivalTime());

        flight.setDurationMinutes(
                (int) duration);

        flight.setLayoverAvailable(
                requestDto.getLayoverAvailable());

        flight.setLayoverLocation(
                requestDto.getLayoverLocation());

        flight.setLayoverDurationMinutes(
                requestDto.getLayoverDurationMinutes());

        flight.setFare(
                requestDto.getFare());

        flight.setAvailableSeats(
                requestDto.getAvailableSeats());

        Flight updatedFlight =
                flightRepository.save(flight);

        return convertToResponseDto(updatedFlight);
    }

    // DELETE FLIGHT
    public void deleteFlight(Long flightId) {

        Flight flight = flightRepository
                .findById(flightId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with id : "
                                        + flightId));

        flightRepository.delete(flight);
    }

    // SEARCH FLIGHTS
    public List<FlightResponseDto> searchFlights(
            FlightSearchRequestDto requestDto) {

        validateSearchRequest(requestDto);

        List<Flight> flights =
                flightRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
                requestDto.getSource(),
                requestDto.getDestination()
        );

        return flights.stream()

                .filter(flight ->

                        flight.getAvailableSeats() >=
                                requestDto.getNumberOfPassengers()

                                &&

                                flight.getDepartureTime()
                                        .toLocalDate()
                                        .equals(
                                                requestDto.getTravelDate()))

                .map(this::convertToResponseDto)

                .collect(Collectors.toList());
    }

    // VALIDATE FLIGHT REQUEST
    private void validateFlight(
            FlightRequestDto requestDto) {

        if (requestDto.getSource()
                .equalsIgnoreCase(
                        requestDto.getDestination())) {

            throw new ValidationException(
                    "Source and destination cannot be same");
        }

        if (requestDto.getDepartureTime()
                .isAfter(requestDto.getArrivalTime())) {

            throw new ValidationException(
                    "Departure time must be before arrival time");
        }

        if (requestDto.getFare() <= 0) {

            throw new ValidationException(
                    "Fare should be greater than zero");
        }

        if (requestDto.getAvailableSeats() <= 0) {

            throw new ValidationException(
                    "Available seats should be greater than zero");
        }
    }

    // VALIDATE SEARCH REQUEST
    private void validateSearchRequest(
            FlightSearchRequestDto requestDto) {

        LocalDate maxDate =
                LocalDate.now().plusMonths(3);

        if (requestDto.getTravelDate()
                .isAfter(maxDate)) {

            throw new ValidationException(
                    "Travel date cannot exceed 3 months");
        }

        if (requestDto.getNumberOfPassengers() < 1
                || requestDto.getNumberOfPassengers() > 10) {

            throw new ValidationException(
                    "Passenger count must be between 1 and 10");
        }

        if (requestDto.getSource()
                .equalsIgnoreCase(
                        requestDto.getDestination())) {

            throw new ValidationException(
                    "Source and destination cannot be same");
        }
    }

    // ENTITY -> DTO
    private FlightResponseDto convertToResponseDto(
            Flight flight) {

        return FlightResponseDto.builder()
                .flightId(flight.getFlightId())
                .flightNumber(flight.getFlightNumber())
                .airlineName(flight.getAirlineName())
                .source(flight.getSource())
                .destination(flight.getDestination())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .durationMinutes(
                        flight.getDurationMinutes())
                .fare(flight.getFare())
                .availableSeats(
                        flight.getAvailableSeats())
                .layoverAvailable(
                        flight.getLayoverAvailable())
                .layoverLocation(
                        flight.getLayoverLocation())
                .layoverDurationMinutes(
                        flight.getLayoverDurationMinutes())
                .build();
    }
}
