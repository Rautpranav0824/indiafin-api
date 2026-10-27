import http from 'k6/http';
import { check } from 'k6';
import { SharedArray } from 'k6/data';

const codes = new SharedArray('codes', () =>
  open('./codes.txt').trim().split('\n'));

const KEY = __ENV.INDIAFIN_API_KEY;
if (!KEY) { throw new Error('INDIAFIN_API_KEY is not set'); }

export const options = {
  vus: 50,
  duration: '30s',
  summaryTrendStats: ['avg', 'p(50)', 'p(95)', 'p(99)', 'max'],
  thresholds: { http_req_failed: ['rate<0.01'] },
};

export default function () {
  const code = codes[Math.floor(Math.random() * codes.length)];
  const res = http.get(`http://localhost:8080/ifsc/${code}`,
    { headers: { 'X-API-Key': KEY } });
  check(res, { 'status 200': (r) => r.status === 200 });
}
