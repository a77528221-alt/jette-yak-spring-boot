import test from 'node:test';
import assert from 'node:assert/strict';
import { readCsrfToken, withCsrf } from './csrf.ts';

function browser(cookie = '') {
  const calls = [];
  const state = { cookie };
  const fetch = withCsrf(async (url, options) => {
    calls.push([url, options]);
    if (url === '/api/auth/csrf') state.cookie = 'theme=a; XSRF-TOKEN=new-token';
    return { ok: true };
  }, () => state.cookie);
  return { calls, fetch };
}

test('쿠키에서 XSRF-TOKEN 값만 읽기', () => {
  assert.equal(readCsrfToken('a=1; XSRF-TOKEN=abc%3D; b=2'), 'abc=');
  assert.equal(readCsrfToken('MY-XSRF-TOKEN=x'), '');
  assert.equal(readCsrfToken(''), '');
});

test('저장 요청에 헤더를 붙이고 원래 설정 유지', async () => {
  const { calls, fetch } = browser('XSRF-TOKEN=t1');
  const signal = new AbortController().signal;
  await fetch('/api/calendar', { method: 'post', body: '{}', signal, headers: { 'Content-Type': 'application/json' } });
  const [, options] = calls[0];
  assert.equal(calls.length, 1);
  assert.equal(options.headers.get('X-XSRF-TOKEN'), 't1');
  assert.equal(options.headers.get('Content-Type'), 'application/json');
  assert.equal(options.body, '{}');
  assert.equal(options.signal, signal);
});

test('조회 요청과 다른 사이트에는 헤더를 붙이지 않음', async () => {
  const { calls, fetch } = browser('XSRF-TOKEN=t1');
  await fetch('/api/calendar');
  await fetch('https://example.com/api/x', { method: 'POST' });
  await fetch('data:text/plain,a');
  assert.ok(calls.every(([, options]) => !options.headers));
});

test('쿠키가 없으면 먼저 한 번만 받아 오기', async () => {
  const { calls, fetch } = browser();
  await Promise.all([fetch('/api/a', { method: 'POST' }), fetch('/api/b', { method: 'DELETE' })]);
  const urls = calls.map(([url]) => url);
  assert.equal(urls[0], '/api/auth/csrf');
  assert.deepEqual(urls.slice(1).sort(), ['/api/a', '/api/b']);
  assert.equal(calls[1][1].headers.get('X-XSRF-TOKEN'), 'new-token');
  assert.equal(calls[2][1].headers.get('X-XSRF-TOKEN'), 'new-token');
});
