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

  const planeId = createPlane(params);
  const originId = createSourceAirport(params);
  const destinationId = createDestinationAirport(params);
  sleep(2);

  // Missing employee microservice messaging
  const captainId = 1;
  const copilotId = 2;
  const cabinCrewId = 3;

  const flightId = createFlight(
    originId,
    destinationId,
    planeId,
    captainId,
    copilotId,
    cabinCrewId,
    params
  );

  console.log(`Flight ID=${flightId}`);

  sleep(1);
}

function createPlane(params) {
  return postResource(
    'Plane created',
    `${SERVICE.plane}/planes`,
    {
      registrationCode: `OK-${Math.random().toString(36).substring(2, 6).toUpperCase()}`,
      modelId: 1,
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

    if (res.status === 200 || res.status === 201) {
      return res.json('id');
    }

    if (res.status !== 400) {
      console.error(`Origin airport fatal error: ${res.status}`);
      return null;
    }

    sleep(1);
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

    if (res.status === 200 || res.status === 201) {
      return res.json('id');
    }

    if (res.status !== 400) {
      console.error(`Destination airport fatal error: ${res.status}`);
      return null;
    }

    sleep(1);
  }
}

function createFlight(
  originId,
  destinationId,
  planeId,
  captainId,
  copilotId,
  cabinCrewId,
  params
) {
  return postResource(
    'Flight created',
    `${SERVICE.flight}/flights`,
    {
      originId,
      destinationId,
      gateCode: 'A12',
      scheduledDeparture: '2026-06-03T10:00:00Z',
      scheduledArrival: '2026-06-03T12:00:00Z',
      aircraftId: planeId,
      captainId,
      copilotId,
      cabinCrewIds: [cabinCrewId],
    },
    params
  );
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
  const chars =
    'ABCDEFGHIJKLMNOPQRSTUVWXYZ' +
    'abcdefghijklmnopqrstuvwxyz' +
    '0123456789' +
    '*#<>[]{}()_+-=!?@&$%^|~;:,./\\\'"';

  let result = '';
  for (let i = 0; i < length; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return result;
}