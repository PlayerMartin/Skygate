# Airport Manager

Airport Manager is a Maven multi-module Spring Boot project that models a small airport operations system as separate
microservices. The repository is organized around independent services for airports, planes, flights, and employees.

## Architecture

The root project aggregates five modules:

| Service            | Port   | Purpose                                                                           |
|--------------------|--------|-----------------------------------------------------------------------------------|
| `airport-service`  | `8081` | Manages airports and airport-specific calculations like local time and distance   |
| `employee-service` | `8082` | Manages employees and airplane crews, their qualifications and availability slots |
| `flight-service`   | `8083` | Manages flights, their lifecycle, crew assignment, and aircraft assignment        |
| `plane-service`    | `8084` | Manages planes, their availability, range, and maintenance state                  |
| `game-service`     | `8080` | Bonus demo simulation service                                                     |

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

## Game Service (Demo Service)

`game-service` is a bonus demo service that orchestrates all other microservices in an accelerated time simulation. It
provides a simple web UI to watch flights progress through their lifecycle in real time.

**Features:**

- Configurable accelerated simulation clock
- Live dashboard showing flights, planes, airports, and an event log
- Automatic flight departures, arrivals, delays, and maintenance events

**Access**: Navigate to `http://localhost:8080`, log in via OAuth2, and click Start.

### Demo

![Airport Manager demo](media/AirportManager_DEMO.gif)

<video src="media/AirportManager_DEMO.mp4" controls width="100%"></video>

## Diagrams

### Use case

![UseCase](media/usecase.png)

### Dto class diagram

![Dto](media/class-diagram-dto1.png)
![Dto](media/class-diagram-dto2.png)

### Event storming

![EventStorming](media/eventstorming.png)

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
- `game-service`: `8080`

### Run with Docker Compose

```bash
docker compose up --build
```

## Testing

Run tests for the whole project:

```bash
./mvnw test
```

## Load Testing

### Scenario and Goals

The load testing suite simulates concurrent flight creation scenarios to evaluate system performance under peak load
conditions. The test demonstrates:

- **High Concurrent User Load**: Ramping up to 100 virtual users over 20 seconds, maintaining peak load for 20 seconds,
  then ramping down over 20 seconds (total 60 seconds)
- **Complete Flight Workflow**: Each iteration creates a complete flight including plane, origin/destination airports,
  and flight assignment
- **Intelligent Retry Logic**: Airport creation includes automatic retry logic to handle airport code conflicts,
  ensuring resilient test execution
- **Realistic API Usage**: Tests the entire microservice chain (airport, plane, flight services) working together

**Note**: This test is not precisely realistic in production scenarios, as new airports wouldn't be created so
frequently. However, it effectively stress-tests the entire solution's ability to handle concurrent requests.

### Test Results

```
█ TOTAL RESULTS 

    checks_total.......: 2412    34.949418/s
    checks_succeeded...: 100.00% 2412 out of 2412
    checks_failed......: 0.00%   0 out of 2412

    ✓ Plane model created successful
    ✓ Plane created successful
    ✓ Employee created (John Doe) successful
    ✓ Employee created (Jane Smith) successful
    ✓ Employee created (Alice Brown) successful
    ✓ Flight created successful

    HTTP
    http_req_duration..............: avg=17.73ms min=7.28ms med=13.82ms max=280.09ms p(90)=29.24ms p(95)=38.24ms
      { expected_response:true }...: avg=17.77ms min=7.28ms med=13.83ms max=280.09ms p(90)=29.27ms p(95)=38.25ms
    http_req_failed................: 0.49%  20 out of 4040
    http_reqs......................: 4040   58.538827/s

    EXECUTION
    iteration_duration.............: avg=11.38s  min=11.13s med=11.18s  max=15.41s   p(90)=11.25s  p(95)=11.4s
    iterations.....................: 402    5.824903/s
    vus............................: 1      min=1          max=100
    vus_max........................: 100    min=100        max=100

    NETWORK
    data_received..................: 1.9 MB 28 kB/s
    data_sent......................: 4.5 MB 65 kB/s
```

### Results Analysis

- **Full Workflow Coverage**: Each iteration creates a plane model, plane, two airports with gates, three employees (
  captain, copilot, cabin crew), and a flight — 6 checks per iteration
- **Average Response Time**: 17.73ms across 4040 HTTP requests, p(95) at 38.24ms
- **Check Success Rate**: 100% (2412 out of 2412 checks passed)
- **Throughput**: 58.5 HTTP requests per second
- **Iteration Duration**: 11.38s average (includes 6-second wait for event propagation across services)

### Running the Load Test

1. **Compile the project**:
   ```bash
   ./mvnw clean install
   ```

2. **Start the application stack**:
   ```bash
   docker compose up --build
   ```

3. **Obtain authentication token**:
    - Navigate to `http://localhost:8090`
    - Authorize using the OAuth2 flow
    - Extract the JWT token using the helper endpoint

4. **Execute the k6 load test**:
   ```bash
   k6 run -e TOKEN="<your-jwt-token>" .\load-testing\k6-script.js
   ```

## Observability and Monitoring

The application stack includes several tools for monitoring, tracing, and authentication:

### Swagger Auth UI

**Purpose**: OAuth2 authentication and API documentation interface

- **URL**: `http://localhost:8090`
- **Role**: Handles OAuth2 authorization flow and provides a helper endpoint to extract JWT tokens
- **Usage**: Required for obtaining authentication tokens to run the load test and access APIs

### Zipkin

**Purpose**: Distributed request tracing and performance analysis

- **URL**: `http://localhost:9411`
- **Role**: Collects and visualizes distributed traces from all microservices
- **Features**: Track request flow across services, identify bottlenecks, analyze service dependencies

### Prometheus

**Purpose**: Metrics collection and time-series database

- **URL**: `http://localhost:9090`
- **Role**: Scrapes metrics from all services for real-time monitoring
- **Integration**: Data source for Grafana dashboards

### Grafana

**Purpose**: Metrics visualization and dashboards

- **URL**: `http://localhost:3000`
- **Default Credentials**:
    - Username: `admin`
    - Password: `admin`
- **Role**: Visualizes Prometheus metrics with pre-configured dashboards
- **Features**: Real-time performance monitoring, alerting, custom dashboard creation

```text
airport-manager/
├── airport-service/
├── employee-service/
├── flight-service/
├── game-service/
├── plane-service/
├── media/
├── docker-compose.yml
└── pom.xml
```

## Future changes/ideas

- real-time map of plane positions
- simulation of airport tourists

### Usage of General Artificial Intelligence

LLMs were used to:

- generate certain test cases
- To write readme skeleton
- For generation of ideas
- General coding assistance

All AI contributions were meticulously proof-checked by a carbon-based life form and we take full responsibility for the
generated code.

ᵖᵘᵇᵍ
