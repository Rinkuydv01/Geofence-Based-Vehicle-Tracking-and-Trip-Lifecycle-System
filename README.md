# Geofence-Based-Vehicle-Tracking-and-Trip-Lifecycle-System

## Overview

This project is a simple backend simulation of a vehicle tracking system.

It processes GPS location events and manages the trip lifecycle using geofence detection.

The system:
- Detects when the vehicle reaches employee pickup locations
- Detects when the vehicle reaches the office
- Automatically completes the trip after all pickups are done and office is reached


## How It Works

1. A trip is created with:
   - Pickup locations (LPU, Phagwara)
   - Office location (Jalandhar)

2. The vehicle sends GPS location events.

3. The system:
   - Starts the trip on the first valid event
   - Marks pickup as completed when vehicle enters pickup geofence
   - Completes the trip when vehicle enters office geofence


## Features

- Geofence-based pickup detection
- Geofence-based office arrival detection
- Trip state management (STARTED → IN_PROGRESS → COMPLETED)
- Event-based location processing
- Distance calculation using Haversine formula


## Main Classes

- `GeoPoint` – Stores latitude and longitude
- `Geofence` – Defines circular area
- `PickupPoint` – Represents employee pickup stop
- `LocationEvent` – Represents incoming GPS event
- `Trip` – Stores trip details and status
- `TripEngine` – Contains main business logic
- `Main` – Entry point of the program
