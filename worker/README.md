# Cloudflare Worker proxy

This Worker keeps the Gemini API key on the server. The Android app only sends a prompt and a shared app token.

## Deploy

```bash
cd worker
npx wrangler login
npx wrangler secret put GEMINI_API_KEY
npx wrangler secret put APP_TOKEN
npx wrangler deploy
```

Use a long random value for `APP_TOKEN`. After deployment, copy the `workers.dev` URL.

## Connect GitHub Actions

In the repository, open Settings > Secrets and variables > Actions and add:

- `GEMINI_PROXY_URL` - the deployed Worker URL
- `GEMINI_PROXY_TOKEN` - the same value used for the `APP_TOKEN` secret

Then run the Build Gemini APK workflow. The APK will not contain the Gemini API key.
