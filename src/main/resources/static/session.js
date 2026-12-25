// Obtain a fresh Spring Security token for same-origin writes.
(() => {
  const request = window.fetch.bind(window);
  window.fetch = async (input, init = {}) => {
    if (/^(POST|PUT|PATCH|DELETE)$/i.test(init.method) && new URL(input,location.href).origin === location.origin) {
      const response = await request('/api/auth/csrf', {cache:'no-store'});
      if (!response.ok) throw new Error('Please refresh your session.');
      const headers = new Headers(init.headers);
      headers.set('X-CSRF-TOKEN', (await response.json()).token);
      return request(input, {...init, headers});
    }
    return request(input, init);
  };
})();