# 403 Forbidden Error - Debugging Guide

## Problem
When attempting to import a file via `/api/import/file` endpoint, you're getting:
```
POST http://localhost:8080/import/file 403 (Forbidden)
```

## What I've Done to Help

### 1. Enhanced Error Handling
- Added detailed logging in `page-placeholder.component.ts`
- Added JWT interceptor debugging in `jwt.interceptor.ts`
- Component now logs:
  - Request URL being sent
  - FormData contents (file name, dates)
  - HTTP status and error details
  - Specific error messages for different status codes

### 2. Verified Backend Configuration
✅ Backend security config allows `/api/import/**` endpoints without authentication
✅ CORS is properly configured for `http://localhost:4200`
✅ Multipart file upload is enabled (max 10MB)
✅ ImportController endpoint exists at `/api/import/file`

## Debugging Steps - DO THIS NOW

### Step 1: Open Browser DevTools
1. Press `F12` to open Developer Tools
2. Go to the **Console** tab

### Step 2: Try to Import a File
1. Select a file (CSV, XLSX, or TXT)
2. Set date range
3. Click the "Importer" button
4. Watch the console for these logs:

```
🔍 Requesting URL: http://localhost:8080/api/import/file
📦 FormData contents: { file: "yourfile.csv", dateDebut: "2025-01-01", dateFin: "2025-01-31" }
🔐 JWT Interceptor: { url: "...", hasToken: true, isPublicRoute: false, headerSet: true }
```

### Step 3: Check Network Tab
1. Click the **Network** tab
2. Find the POST request to `/import/file` or `/api/import/file`
3. Check the **Request Headers**:
   - Look for `Authorization: Bearer <token>`
   - If missing → User is not authenticated

4. Check the **Response**:
   - Look at the response body for error details
   - Status should be 403 with error message

## Common Causes & Solutions

### ❌ Issue 1: No Authorization Header
**If you see NO `Authorization: Bearer` header:**

```typescript
// Problem: Token not in localStorage
localStorage.getItem('stat_access_token')  // Returns null
```

**Solution:** Make sure you're logged in
1. Go to `/login`
2. Enter your credentials
3. Verify login was successful (should see username in topbar)
4. Try import again

### ❌ Issue 2: Token is Expired
**If the token exists but is too old:**

```typescript
localStorage.getItem('stat_expiry')  // Check expiration time
```

**Solution:**
1. Logout (click your avatar → Logout)
2. Login again
3. Try import again

### ❌ Issue 3: Invalid Token
**If Authorization header is present but server still returns 403:**

The backend might have additional validation. Check the Response body in Network tab for:
- `"error": "Invalid token"`
- `"message": "Token has expired"`
- `"error": "Insufficient permissions"`

**Solution:**
1. Logout and login again to refresh the token
2. If still failing, check backend logs for more details

### ❌ Issue 4: File Format Not Supported
**Response shows:** `"Format de fichier non supporté"`

**Solution:** Only use these file types:
- `.xlsx` (Excel)
- `.csv` (Comma-separated values)
- `.txt` (Text file)

### ❌ Issue 5: Date Format Issues
**Response shows date-related errors:**

**Solution:** Ensure date inputs are provided. The expected format is handled by the date input field, but verify:
1. Start date is filled in
2. End date is filled in
3. Start date is before end date

## Complete Debugging Checklist

- [ ] Are you logged in? (Check if username appears in topbar)
- [ ] Is the token in localStorage? (DevTools → Application → LocalStorage → Look for `stat_access_token`)
- [ ] Is the token not expired? (Check `stat_expiry` is greater than current time in milliseconds)
- [ ] Does the request URL include `/api/import/file`? (Network tab)
- [ ] Does the Authorization header have a Bearer token? (Network tab → Request Headers)
- [ ] Is the file a supported format? (.csv, .xlsx, .txt)
- [ ] Are both date fields filled in?
- [ ] Is the backend running on `http://localhost:8080`?
- [ ] Did the browser console show the 🔍 and 📦 logs?

## Backend Endpoint Details

```
Method: POST
URL: http://localhost:8080/api/import/file
Parameters:
  - file (MultipartFile) - The file to import
  - dateDebut (String) - Start date (format: YYYY-MM-DD)
  - dateFin (String) - End date (format: YYYY-MM-DD)
Returns: ImportResponse with:
  - totalLignes: Total lines in file
  - importees: Successfully imported
  - rejetees: Rejected lines
  - erreurs: List of errors
  - anomalies: List of data anomalies
```

## If Still Failing

Copy the console output and check:

1. **Full error message from console**
2. **Response body from Network tab**
3. **Complete Authorization header content**
4. **Backend server logs** (if you have access)

Then provide these to your team for further investigation.

## Files Modified

- `/src/app/page-placeholder.component.ts` - Added detailed logging and error handling
- `/src/app/core/interceptors/jwt.interceptor.ts` - Added request debugging

Both files now provide comprehensive logging to help diagnose the 403 error.
