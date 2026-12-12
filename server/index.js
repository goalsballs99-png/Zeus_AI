import http from 'node:http';
import { timingSafeEqual } from 'node:crypto';

const port = Number(process.env.PORT || 3000);
const apiKey = process.env.OPENAI_API_KEY?.trim();
const token = process.env.ZEUS_ACCESS_TOKEN;

function authorized(req) {
  if (!token) return false;
  const a = Buffer.from(req.headers.authorization || '');
  const b = Buffer.from(`Bearer ${token}`);
  return a.length === b.length && timingSafeEqual(a, b);
}

const server = http.createServer(async (req, res) => {
  res.setHeader('Content-Type', 'application/json; charset=utf-8');
  res.setHeader('Cache-Control', 'no-store');

  const send = (status, data) => {
    res.statusCode = status;
    res.end(JSON.stringify(data));
  };

  const path = new URL(req.url, 'http://localhost').pathname;

  if (req.method === 'GET' && path === '/health') {
    return send(200, { status: 'ok', service: 'zeus-ai' });
  }

  if (req.method === 'GET' && path === '/api/capabilities') {
    return send(200, {
      capabilities: ['chat', 'image', 'video', 'audio', 'templates'].map(id => ({
        id,
        status: id === 'chat' && apiKey && token
          ? 'configured' : 'not_configured'
      }))
    });
  }

  if (req.method === 'POST' && path === '/api/chat') {
    if (!authorized(req)) {
      return send(401, { error: 'unauthorized' });
    }

    if (!apiKey) {
      return send(503, { error: 'api_not_configured' });
    }

    try {
      let body = '';

      for await (const chunk of req) {
        body += chunk;
        if (Buffer.byteLength(body) > 32000) {
          return send(413, { error: 'request_too_large' });
        }
      }

      let data;
      try {
        data = JSON.parse(body);
      } catch {
        return send(400, { error: 'invalid_json' });
      }

      const message = data?.message;

      if (typeof message !== 'string' || !message.trim() || message.length > 8000) {
        return send(400, { error: 'invalid_message' });
      }

      const response = await fetch('https://api.openai.com/v1/responses', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${apiKey}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          model: process.env.OPENAI_MODEL || 'gpt-5-mini',
          instructions: 'You are ZEUS AI. Reply in the language of the user.',
          input: message,
          max_output_tokens: 1500,
          store: false
        }),
        signal: AbortSignal.timeout(60000)
      });

      if (!response.ok) {
        const failure = await response.json().catch(() => ({}));
        const safeCode = value => typeof value === 'string' && /^[a-zA-Z0-9_]{1,80}$/.test(value) ? value : 'unknown';
        console.error('OpenAI request failed', { status: response.status, code: safeCode(failure.error?.code), type: safeCode(failure.error?.type), requestId: response.headers.get('x-request-id') });
        return send(response.status === 429 ? 429 : 502, {
          error: 'ai_request_failed',
          upstream_status: response.status
        });
      }

      const result = await response.json();

      const reply = (result.output || [])
        .flatMap(item => item.content || [])
        .filter(item => item.type === 'output_text')
        .map(item => item.text)
        .join('\n');

      return send(200, { reply });

    } catch (err) {
      console.error('Chat request failed', { name: err?.name, code: err?.cause?.code });
      return send(500, { error: 'server_error' });
    }
  }

  return send(404, { error: 'not_found' });
});

server.listen(port, '0.0.0.0');
