const GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
const TOKEN_URL = "https://generativelanguage.googleapis.com/v1beta/auth_tokens";

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=UTF-8",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Content-Type, X-App-Token",
      "Access-Control-Allow-Methods": "POST, OPTIONS"
    }
  });
}

function authorized(request, env) {
  return Boolean(env.APP_TOKEN) && request.headers.get("X-App-Token") === env.APP_TOKEN;
}

async function createLiveToken(env) {
  if (!env.GEMINI_API_KEY) {
    return json({ error: "GEMINI_API_KEY secret is not configured" }, 500);
  }

  const expire = new Date(Date.now() + 30 * 60 * 1000).toISOString();
  const response = await fetch(TOKEN_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "x-goog-api-key": env.GEMINI_API_KEY
    },
    body: JSON.stringify({ uses: 1, expireTime: expire })
  });

  const raw = await response.text();
  if (!response.ok) {
    let message = `Token HTTP ${response.status}`;
    try {
      message = JSON.parse(raw).error?.message || message;
    } catch (_) {}
    return json({ error: message }, response.status);
  }

  let data = {};
  try {
    data = JSON.parse(raw);
  } catch (_) {}
  if (!data.name) {
    return json({ error: "Ephemeral token was not returned" }, 500);
  }
  return json({ token: data.name });
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return json({ ok: true });
    }
    if (request.method !== "POST") {
      return json({ error: "POST request required" }, 405);
    }
    if (!authorized(request, env)) {
      return json({ error: "Unauthorized" }, 401);
    }

    const path = new URL(request.url).pathname;
    if (path.endsWith("/token")) {
      return createLiveToken(env);
    }

    if (!env.GEMINI_API_KEY) {
      return json({ error: "GEMINI_API_KEY secret is not configured" }, 500);
    }

    let prompt = "";
    try {
      const body = await request.json();
      prompt = String(body.prompt || "").trim();
    } catch (_) {
      return json({ error: "Invalid JSON body" }, 400);
    }
    if (!prompt) {
      return json({ error: "Prompt is required" }, 400);
    }

    const url = new URL(GEMINI_URL);
    url.searchParams.set("key", env.GEMINI_API_KEY);

    const upstream = await fetch(url.toString(), {
      method: "POST",
      headers: { "Content-Type": "application/json; charset=UTF-8" },
      body: JSON.stringify({
        contents: [{ parts: [{ text: prompt }] }]
      })
    });

    const raw = await upstream.text();
    if (!upstream.ok) {
      let message = `Gemini HTTP ${upstream.status}`;
      try {
        message = JSON.parse(raw).error?.message || message;
      } catch (_) {}
      return json({ error: message }, upstream.status);
    }

    let data = {};
    try {
      data = JSON.parse(raw);
    } catch (_) {}

    const parts = data.candidates?.[0]?.content?.parts || [];
    const reply = parts.map((part) => part.text || "").join("").trim();
    return json({ reply: reply || "Gemini থেকে কোনো উত্তর পাওয়া যায়নি।" });
  }
};
