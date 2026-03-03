# Car Rental System – Technical Assessment

This project implements a simulated car rental system in Java using object-oriented design.

## Overview

The system allows reserving a car of a given type (Sedan, SUV, Van) for a specified start date/time and number of days. Inventory per car type is limited, and overlapping reservations beyond available capacity are prevented.

Reservations are modeled as half-open time intervals:

[start, end)

Availability is computed by counting overlapping reservations for the requested time window and comparing that to the configured inventory.

## Design

- `CarRentalService`
  - Stores inventory per `CarType`
  - Tracks reservations in memory
  - Prevents overbooking
  - Synchronizes reservation creation per car type to avoid race conditions

- `Reservation`
  - Immutable value object
  - Enforces valid time intervals
  - Provides overlap detection logic

- `CarType`
  - Enum representing supported vehicle categories

## Running the Tests

From the project root:

On macOS/Linux:

./gradlew test

On Windows:

gradlew.bat test
