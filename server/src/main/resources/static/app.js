const f = document.getElementById('f');
const log = document.getElementById('log');
const tokenInput = document.getElementById('token'); // optional, see HTML below

f.addEventListener('submit', (e) => {
  e.preventDefault();
  log.textContent = '';
  const slug = document.getElementById('slug').value.trim();
  const token = (tokenInput?.value || 'dev-admin-123').trim(); // default for local
  if (!slug) return;

  const es = new EventSource(`/api/inboxes/${slug}/events/stream?token=${encodeURIComponent(token)}`);
  es.onmessage = (ev) => { log.textContent = ev.data + "\n" + log.textContent; };
  es.onerror = () => es.close();
});
