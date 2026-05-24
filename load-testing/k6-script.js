import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '20s', target: 100 },
    { duration: '20s', target: 100 },
    { duration: '20s', target: 0 },
  ],
};

const SERVICE = {
  airport: 'http://localhost:8081/api',
  employee: 'http://localhost:8082/api',
  flight: 'http://localhost:8083/api',
  plane: 'http://localhost:8084/api',
};

export default function () {
  const token = __ENV.TOKEN;

  if (!token) {
    console.error('Missing TOKEN environment variable');
    return;
  }

  const params = {
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  };

  const modelId = postResource(
    'Plane model created',
    `${SERVICE.plane}/plane-models`,
    {
      manufacturer: 'Boeing',
      name: '787 Dreamliner',
      capacity: 250,
      rangeKm: 20000,
      speedKmh: 900,
    },
    params
  );

  const planeId = postResource(
    'Plane created',
    `${SERVICE.plane}/planes`,
    {
      registrationCode: `OK-${Math.random().toString(36).substring(2, 6).toUpperCase()}`,
      modelId,
    },
    params
  );

  const originId = createSourceAirport(params);
  const destinationId = createDestinationAirport(params);

  const captainId = createEmployee('John', 'Doe', 'PILOT', params);
  const copilotId = createEmployee('Jane', 'Smith', 'PILOT', params);
  const cabinCrewId = createEmployee('Alice', 'Brown', 'FLIGHT_ATTENDANT', params);

  sleep(6);

  const departure = new Date('2026-06-01T08:00:00Z');
  departure.setDate(departure.getDate() + (__ITER % 60));

  const flightId = postResource(
    'Flight created',
    `${SERVICE.flight}/flights`,
    {
      originId,
      destinationId,
      departureGateCode: 'A',
      arrivalGateCode: 'B',
      scheduledDeparture: departure.toISOString(),
      aircraftId: planeId,
      captainId,
      copilotId,
      cabinCrewIds: [cabinCrewId],
    },
    params
  );

  console.log(`Flight ID=${flightId}`);

  sleep(1);
}

function createEmployee(firstName, lastName, role, params) {
  return postResource(
    `Employee created (${firstName} ${lastName})`,
    `${SERVICE.employee}/employees`,
    {
      firstName,
      lastName,
      role,
      status: 'ACTIVE',
      qualifications: ['SAFETY_TRAINING'],
      languages: ['ENGLISH'],
    },
    params
  );
}

function createSourceAirport(params) {
  while (true) {
    const payload = {
      country: 'Czech Republic',
      city: 'Prague',
      airportCode: randomAirportCode(),
      timeZone: 'Europe/Prague',
      xCoordinate: 14,
      yCoordinate: 50,
    };

    const res = http.post(
      `${SERVICE.airport}/airports`,
      JSON.stringify(payload),
      params
    );

    console.log(`[${res.status}] Origin airport attempt`);
    sleep(2);

    if (res.status === 200 || res.status === 201) {
      const id = res.json('id');
      addGate(id, 'A', params);
      return id;
    }

    if (res.status !== 400) {
      console.error(`Origin airport fatal error: ${res.status}`);
      return null;
    }

    sleep(2);
  }
}

function createDestinationAirport(params) {
  while (true) {
    const payload = {
      country: 'Germany',
      city: 'Berlin',
      airportCode: randomAirportCode(),
      timeZone: 'Europe/Berlin',
      xCoordinate: 13,
      yCoordinate: 52,
    };

    const res = http.post(
      `${SERVICE.airport}/airports`,
      JSON.stringify(payload),
      params
    );

    console.log(`[${res.status}] Destination airport attempt`);
    sleep(2);

    if (res.status === 200 || res.status === 201) {
      const id = res.json('id');
      addGate(id, 'B', params);
      return id;
    }

    if (res.status !== 400) {
      console.error(`Destination airport fatal error: ${res.status}`);
      return null;
    }

    sleep(2);
  }
}

function addGate(airportId, gateCode, params) {
  const res = http.post(
    `${SERVICE.airport}/airports/${airportId}/gates`,
    JSON.stringify({ gateCode }),
    params
  );
  if (res.status >= 400) {
    console.error(`[${res.status}] Failed to add gate ${gateCode}: ${res.body}`);
  } else {
    console.log(`[${res.status}] Gate ${gateCode} added`);
  }
}

function postResource(name, url, payload, params) {
  const response = http.post(url, JSON.stringify(payload), params);

  if (response.status >= 400) {
    console.error(`[${response.status}] ERROR - ${name} failed: ${response.body}`);
  } else {
    console.log(`[${response.status}] ${name}`);
  }

  check(response, {
    [`${name} successful`]: (r) =>
      r.status === 200 || r.status === 201,
  });

  return response.json('id');
}

function randomAirportCode(length = 3) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';

  let result = '';
  for (let i = 0; i < length; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return result;
}
