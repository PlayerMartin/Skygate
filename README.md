# Airport Manager

Airport Manager is a Maven multi-module Spring Boot project that models a small airport operations system as separate microservices. The repository is organized around independent services for airports, planes, flights, and employees.

## Architecture

The root project aggregates four modules:

| Service | Port | Purpose                                                                           |
| --- | --- |-----------------------------------------------------------------------------------|
| `airport-service` | `8081` | Manages airports and airport-specific calculations like local time and distance   |
| `employee-service` | `8082` | Manages employees and airplane crews, their qualifications and availability slots |
| `flight-service` | `8083` | Manages flights, their lifecycle, crew assignment, and aircraft assignment        |
| `plane-service` | `8084` | Manages planes, their availability, range, and maintenance state                  |

All modules inherit from the root Maven project and currently use:

- Java `25`
- Spring Boot `4.0.4`
- Maven Wrapper (`./mvnw`)

## Microservices

### Airport Service

`airport-service` exposes airport management APIs under `/api/airports`.

What it does:

- cruds airports
- returns the current local time for a selected airport
- computes distance between two airports from stored `x/y` coordinates

### Plane Service

`plane-service` exposes plane management APIs under `/api/planes`.

What it does:

- cruds planes
- checks whether a plane can reach a required distance
- changes plane state when it takes off
- changes plane state when it lands
- simulates post-flight maintenance

### Flight Service

`flight-service` exposes flight management APIs under `/api/flights`.

What it does:

- creates and lists flights
- allows searching and filtering of flights
- transitions flights through their operational lifecycle
- assigns crew, aircraft, origin, destination and gate


### Employee Service

`employee-service` exposes employee management APIs under `/api/employees`.

What it does:

- cruds employees
- allows scheduling and planning employees to some time slot (a flight)
- allows finding eligible crews for given flight requirements

## Diagrams
### Use case
![UseCase](diagrams/usecase.png)
### Dto class diagram
![Dto](diagrams/class-diagram-dto1.png)
![Dto](diagrams/class-diagram-dto2.png)
### Event storming
![EventStorming](diagrams/eventstorming.png)



## Build and Run

### Build the project

Build all modules from the repository root:

```bash
./mvnw clean install
```

Default ports:

- `airport-service`: `8081`
- `employee-service`: `8082`
- `flight-service`: `8083`
- `plane-service`: `8084`

### Run with Docker Compose

```bash
docker compose up --build
```

## Testing

Run tests for the whole project:

```bash
./mvnw test
```

## Repository Structure

```text
airport-manager/
├── airport-service/
├── employee-service/
├── flight-service/
├── plane-service/
├── docker-compose.yml
└── pom.xml
```

## Future changes/ideas
- simulation of flights
- real-time map of plane positions
- simulation of aiport tourists

### Usage of General Artificial Intelligence
LLMs were used to:
- generate certain test cases
- To write readme skeleton
- For generation of ideas
- General coding assistance

All AI contributions were meticulously proof-checked by a carbon-based life form and we take full responsibility for the generated code.

ᵖᵘᵇᵍ
