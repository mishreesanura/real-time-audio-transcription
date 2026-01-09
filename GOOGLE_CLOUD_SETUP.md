# Google Cloud Setup Guide

## Step-by-Step Google Cloud Configuration

### 1. Create Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Click "Select a project" at the top
3. Click "New Project"
4. Enter project name (e.g., "audio-transcription")
5. Click "Create"
6. Wait for project creation to complete

### 2. Enable Vertex AI API

1. In the Google Cloud Console, select your project
2. Click on the hamburger menu (☰) → "APIs & Services" → "Library"
3. Search for "Vertex AI API"
4. Click on "Vertex AI API"
5. Click "Enable"
6. Wait for API to be enabled (may take 1-2 minutes)

### 3. Create Service Account

1. Go to "IAM & Admin" → "Service Accounts"
2. Click "Create Service Account"
3. Enter details:
   - **Name**: `audio-transcription-sa`
   - **Description**: `Service account for audio transcription app`
4. Click "Create and Continue"

### 4. Grant Permissions

1. In the "Grant this service account access to project" section
2. Click "Select a role"
3. Choose **"Vertex AI User"** (or "Vertex AI Administrator" for full access)
4. Click "Continue"
5. Click "Done"

### 5. Create and Download Key

1. Find your service account in the list
2. Click on the three dots (⋮) → "Manage keys"
3. Click "Add Key" → "Create new key"
4. Select "JSON" format
5. Click "Create"
6. **Save the downloaded JSON file securely!**
   - Do NOT commit to git
   - Do NOT share publicly
   - Store in a secure location

### 6. Set Environment Variables

#### Windows PowerShell:

```powershell
# Set the path to your credentials file
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\Users\YourName\credentials\audio-transcription.json"

# Set your project ID (find it in Google Cloud Console)
$env:GEMINI_PROJECT_ID="your-project-id"

# Set the region (us-central1 is recommended)
$env:GEMINI_LOCATION="us-central1"

# Verify variables are set
echo $env:GOOGLE_APPLICATION_CREDENTIALS
echo $env:GEMINI_PROJECT_ID
echo $env:GEMINI_LOCATION
```

#### To Make Permanent (PowerShell):

```powershell
# Open PowerShell profile
notepad $PROFILE

# Add these lines to the file:
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\Users\YourName\credentials\audio-transcription.json"
$env:GEMINI_PROJECT_ID="your-project-id"
$env:GEMINI_LOCATION="us-central1"

# Save and close
# Restart PowerShell or run:
. $PROFILE
```

#### Linux/Mac:

```bash
# Add to ~/.bashrc or ~/.zshrc
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/credentials.json"
export GEMINI_PROJECT_ID="your-project-id"
export GEMINI_LOCATION="us-central1"

# Reload shell configuration
source ~/.bashrc  # or source ~/.zshrc
```

### 7. Verify Setup

#### Test with gcloud CLI (Optional):

```bash
# Install gcloud if not already installed
# Windows: Download from https://cloud.google.com/sdk/docs/install

# Authenticate
gcloud auth login

# Set project
gcloud config set project YOUR_PROJECT_ID

# Test Vertex AI access
gcloud ai models list --region=us-central1
```

#### Test with Java Application:

```bash
cd backend
mvn spring-boot:run

# Look for these log messages:
# "Initializing Gemini Service with project: ..."
# "Gemini Service initialized successfully"
```

## Common Issues and Solutions

### Issue 1: "Default credentials not found"

**Error Message:**

```
Could not find default credentials
```

**Solution:**

1. Verify `GOOGLE_APPLICATION_CREDENTIALS` is set:
   ```powershell
   echo $env:GOOGLE_APPLICATION_CREDENTIALS
   ```
2. Check file exists at that path
3. Ensure file is valid JSON
4. Restart your terminal/IDE

### Issue 2: "Permission denied" or "403 Forbidden"

**Error Message:**

```
User does not have permission to access Vertex AI
```

**Solution:**

1. Go to IAM & Admin → Service Accounts
2. Find your service account
3. Ensure it has "Vertex AI User" role
4. If not, add the role:
   - Click on service account
   - Click "Permissions" tab
   - Click "Grant Access"
   - Add "Vertex AI User" role

### Issue 3: "API not enabled"

**Error Message:**

```
Vertex AI API has not been used in project
```

**Solution:**

1. Go to APIs & Services → Library
2. Search "Vertex AI API"
3. Click "Enable"
4. Wait 1-2 minutes
5. Try again

### Issue 4: "Project ID not found"

**Error Message:**

```
The project YOUR_PROJECT_ID does not exist
```

**Solution:**

1. Go to Google Cloud Console
2. Click project dropdown at top
3. Copy the **Project ID** (not the name!)
4. Update `GEMINI_PROJECT_ID` environment variable
5. Project ID format: lowercase letters, numbers, hyphens

### Issue 5: "Invalid JSON key file"

**Error Message:**

```
Error reading credentials from stream
```

**Solution:**

1. Redownload the JSON key file
2. Ensure file is not corrupted
3. Check file permissions (should be readable)
4. Verify file content is valid JSON
5. Update `GOOGLE_APPLICATION_CREDENTIALS` path

### Issue 6: "Region not supported"

**Error Message:**

```
Location 'LOCATION' is not supported
```

**Solution:**
Use one of these supported regions:

- `us-central1` (recommended)
- `us-east1`
- `us-west1`
- `europe-west1`
- `asia-east1`

Update environment variable:

```powershell
$env:GEMINI_LOCATION="us-central1"
```

### Issue 7: "Quota exceeded"

**Error Message:**

```
Quota exceeded for quota metric 'Vertex AI API requests'
```

**Solution:**

1. Go to APIs & Services → Vertex AI API → Quotas
2. Check your quota limits
3. Request quota increase if needed
4. Or wait for quota to reset (usually daily)
5. Consider enabling billing for higher quotas

### Issue 8: "Model not found"

**Error Message:**

```
Model 'gemini-1.5-pro' not found
```

**Solution:**

1. Ensure model name is correct in `application.properties`
2. Available models:
   - `gemini-1.5-pro` (recommended)
   - `gemini-1.5-flash` (faster, cheaper)
   - `gemini-pro`
3. Check model availability in your region

## Billing and Costs

### Understanding Costs

**Gemini API Pricing (as of 2024):**

- Text generation: ~$0.00025 per 1K characters
- Audio processing: ~$0.002 per minute
- Free tier: May be available for new accounts

**Estimated Costs for This App:**

- Per recording session (30 seconds): ~$0.001-0.01
- 100 sessions: ~$0.10-1.00
- 1000 sessions: ~$1.00-10.00

### Enable Billing

1. Go to "Billing" in Google Cloud Console
2. Click "Link a billing account"
3. Follow prompts to add payment method
4. Set up budget alerts (recommended):
   - Go to Billing → Budgets & alerts
   - Create budget (e.g., $10/month)
   - Set alert thresholds (50%, 90%, 100%)

### Monitor Costs

1. Go to Billing → Reports
2. Filter by Vertex AI
3. Check usage and costs
4. Set up alerts for unusual activity

## Security Best Practices

### 1. Protect Credentials

- ✅ Never commit credentials to git
- ✅ Use `.gitignore` to exclude credentials
- ✅ Store in secure location
- ✅ Use environment variables
- ✅ Rotate keys periodically

### 2. Principle of Least Privilege

- ✅ Grant only "Vertex AI User" role
- ❌ Avoid "Owner" or "Editor" roles
- ✅ Create separate service accounts per environment
- ✅ Review IAM permissions regularly

### 3. Monitoring

- ✅ Enable Cloud Audit Logs
- ✅ Set up unusual activity alerts
- ✅ Monitor API usage
- ✅ Review access logs

### 4. Production Considerations

- Use Workload Identity (GKE)
- Use Secret Manager for credentials
- Implement API key rotation
- Use VPC Service Controls
- Enable encryption at rest

## Verification Checklist

Before running the application, verify:

- [ ] Google Cloud project created
- [ ] Vertex AI API enabled
- [ ] Service account created with "Vertex AI User" role
- [ ] JSON key downloaded and saved securely
- [ ] `GOOGLE_APPLICATION_CREDENTIALS` environment variable set
- [ ] `GEMINI_PROJECT_ID` environment variable set
- [ ] `GEMINI_LOCATION` environment variable set
- [ ] Billing enabled (if required)
- [ ] Environment variables verified with `echo` command
- [ ] Terminal/IDE restarted after setting variables

## Testing Credentials

Create a simple test to verify credentials work:

```java
// Quick test in GeminiService constructor
try {
    log.info("Testing Vertex AI connection...");
    var testModel = new GenerativeModel("gemini-1.5-pro", vertexAI);
    log.info("✓ Vertex AI connection successful!");
} catch (Exception e) {
    log.error("✗ Vertex AI connection failed: {}", e.getMessage());
}
```

## Alternative: Using API Key (Simpler but Less Secure)

If service account setup is problematic, you can use API key:

1. Go to APIs & Services → Credentials
2. Click "Create Credentials" → "API Key"
3. Copy the API key
4. Set environment variable:
   ```powershell
   $env:GEMINI_API_KEY="your-api-key"
   ```

**Note:** API keys are less secure than service accounts. Use only for testing.

## Getting Help

### Official Documentation

- [Vertex AI Documentation](https://cloud.google.com/vertex-ai/docs)
- [Gemini API Documentation](https://cloud.google.com/vertex-ai/docs/generative-ai/model-reference/gemini)
- [Service Account Documentation](https://cloud.google.com/iam/docs/service-accounts)

### Support Channels

- Google Cloud Console → Support
- [Stack Overflow](https://stackoverflow.com/questions/tagged/google-cloud-platform)
- [Google Cloud Community](https://www.googlecloudcommunity.com/)

### Debug Logging

Enable detailed logging in `application.properties`:

```properties
logging.level.com.google.cloud=DEBUG
logging.level.com.prepxl=TRACE
```

## Quick Reference

### Environment Variables

```powershell
# Required
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\credentials.json"
$env:GEMINI_PROJECT_ID="your-project-id"

# Optional (have defaults)
$env:GEMINI_LOCATION="us-central1"
$env:GEMINI_MODEL="gemini-1.5-pro"
```

### Find Your Project ID

```
Google Cloud Console → Project dropdown at top → Copy "Project ID"
```

### Supported Regions

- us-central1 (Iowa)
- us-east1 (South Carolina)
- us-west1 (Oregon)
- europe-west1 (Belgium)
- asia-east1 (Taiwan)

### Check Credentials Path

```powershell
Test-Path $env:GOOGLE_APPLICATION_CREDENTIALS
# Should return: True
```
