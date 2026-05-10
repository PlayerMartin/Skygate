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

## Load Testing

### Scenario and Goals

The load testing suite simulates concurrent flight creation scenarios to evaluate system performance under peak load conditions. The test demonstrates:

- **High Concurrent User Load**: Ramping up to 100 virtual users over 20 seconds, maintaining peak load for 20 seconds, then ramping down over 20 seconds (total 60 seconds)
- **Complete Flight Workflow**: Each iteration creates a complete flight including plane, origin/destination airports, and flight assignment
- **Intelligent Retry Logic**: Airport creation includes automatic retry logic to handle airport code conflicts, ensuring resilient test execution
- **Realistic API Usage**: Tests the entire microservice chain (airport, plane, flight services) working together

**Note**: This test is not precisely realistic in production scenarios, as new airports wouldn't be created so frequently. However, it effectively stress-tests the entire solution's ability to handle concurrent requests.

### Test Results

```
█ TOTAL RESULTS 

    checks_total.......: 2640    42.574075/s
    checks_succeeded...: 100.00% 2640 out of 2640
    checks_failed......: 0.00%   0 out of 2640

    ✓ Plane created successful
    ✓ Flight created successful

    HTTP
    http_req_duration..............: avg=36.99ms min=5.45ms med=30.91ms max=487.39ms p(90)=63.31ms p(95)=77.6ms 
      { expected_response:true }...: avg=37.03ms min=9.15ms med=30.93ms max=487.39ms p(90)=63.32ms p(95)=77.69ms
    http_req_failed................: 0.18%  10 out of 5290
    http_reqs......................: 5290   85.309415/s

    EXECUTION
    iteration_duration.............: avg=3.16s   min=3.05s  med=3.14s   max=4.23s    p(90)=3.23s   p(95)=3.26s  
    iterations.....................: 1320   21.287037/s
    vus............................: 2      min=2          max=100
    vus_max........................: 100    min=100       max=100

    NETWORK
    data_received..................: 2.8 MB 45 kB/s
    data_sent......................: 6.0 MB 96 kB/s
```

### Results Analysis

- **Exceptional Throughput**: The application processed 5290 HTTP requests at ~85.3 req/s with an average response time of 36.99ms
- **High Concurrency**: Successfully handled up to 100 concurrent virtual users with consistent performance
- **Scalability**: Average iteration time remained stable at ~3.16s per workflow across all 1320 iterations
- **Minimal Failures**: Only 0.18% HTTP request failures (10 out of 5290), likely due to heavy load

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
