// 서버(Spring Security)는 저장·수정·삭제 요청에 X-XSRF-TOKEN 헤더가 있어야 받아 준다.
// 값은 서버가 준 XSRF-TOKEN 쿠키에 있고, 다른 사이트는 이 쿠키를 읽을 수 없다.
const readOnly = ['GET', 'HEAD', 'OPTIONS'];

export function readCsrfToken(cookie: string): string {
  const found = cookie.split('; ').find(item => item.startsWith('XSRF-TOKEN='));
  return found ? decodeURIComponent(found.slice('XSRF-TOKEN='.length)) : '';
}

/** 우리 서버(/api)로 보내는 요청에만 헤더를 붙이는 fetch를 만든다. */
export function withCsrf(originalFetch: typeof fetch, getCookie: () => string): typeof fetch {
  let preparing: Promise<Response> | null = null;
  return async (url: RequestInfo | URL, options: RequestInit = {}) => {
    const method = (options.method || 'GET').toUpperCase();
    if (typeof url !== 'string' || !url.startsWith('/api/') || readOnly.includes(method)) {
      return originalFetch(url, options);
    }
    if (!readCsrfToken(getCookie())) {
      // 첫 요청이 저장이면 쿠키부터 받는다. 동시에 여러 번 부르지 않도록 하나를 함께 기다림
      preparing ||= originalFetch('/api/auth/csrf').finally(() => { preparing = null; });
      await preparing;
    }
    const headers = new Headers(options.headers);
    headers.set('X-XSRF-TOKEN', readCsrfToken(getCookie()));
    return originalFetch(url, { ...options, headers });
  };
}
