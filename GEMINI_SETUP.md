# Simple Gemini API Setup Guide

## Get Your Free API Key (2 Minutes!)

### Step 1: Get API Key

1. Go to: **https://aistudio.google.com/app/apikey**
2. Sign in with your Google account
3. Click **"Create API Key"** button
4. Copy the generated API key

That's it! No Google Cloud project, no service accounts, no billing setup needed!

### Step 2: Set Environment Variable

Open PowerShell and run:

```powershell
$env:GEMINI_API_KEY="paste-your-api-key-here"
```

### Step 3: Start the Application

```powershell
# In d:\prepxl directory
cd backend
mvn spring-boot:run
```

In a new terminal:

```powershell
cd frontend
npm run dev
```

Open browser: **http://localhost:3000**

## That's It!

You now have:

- ✅ Free Gemini API access
- ✅ No billing required (generous free tier)
- ✅ No complex Google Cloud setup
- ✅ Ready to transcribe audio in real-time!

## Free Tier Limits

- 15 requests per minute
- 1,500 requests per day
- 1 million tokens per day

**Perfect for testing and demos!**

## Troubleshooting

### Error: "API key not valid"

- Make sure you copied the full API key
- Check for extra spaces
- Verify environment variable: `echo $env:GEMINI_API_KEY`

### Error: "Model not found"

- Default model is `gemini-2.0-flash-exp`
- If not available, try: `gemini-1.5-flash`
- Set via: `$env:GEMINI_MODEL="gemini-1.5-flash"`

### Error: "Quota exceeded"

- You've hit free tier limits
- Wait a minute and try again
- Or upgrade to paid tier at https://ai.google.dev/pricing

## Model Options

| Model                | Best For        | Speed  |
| -------------------- | --------------- | ------ |
| gemini-2.0-flash-exp | Latest, fastest | ⚡⚡⚡ |
| gemini-1.5-flash     | Balanced        | ⚡⚡   |
| gemini-1.5-pro       | Most accurate   | ⚡     |

Default is `gemini-2.0-flash-exp` - perfect for real-time transcription!
