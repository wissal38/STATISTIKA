# 500 Error Fix - Import File Format Issue

## Problem Summary

You're now getting a **500 Internal Server Error** instead of 403, which means:
- ✅ Authentication is working (JWT token is being sent)
- ❌ Backend is crashing during file processing

## Root Cause

The backend expects Excel/CSV files with a **very specific structure**:
- **36+ columns** in a precise order
- **Specific column names and positions**
- **Data starting from row 2** (row 1 is header)

If your file doesn't match this format, the backend crashes with a NullPointerException → 500 error.

## What I Fixed

Added better error handling to:
1. ✅ Check file has minimum 36 columns BEFORE processing
2. ✅ Catch NullPointerException and return clear error message
3. ✅ Log exceptions to backend console for debugging
4. ✅ Validate date parameters before processing

## Expected File Structure

### Required Excel File Format (.xlsx)

```
Column Position | Field Name          | Type         | Required?
0               | PR_CODE            | String       | YES (cannot be empty)
1               | PR_AN              | String       | YES (cannot be empty)
2               | PORT_NUM           | String       | YES (cannot be empty)
3               | DdArrRade          | Date (dd-MM-yy) | Optional
4               | DdhhEntree         | DateTime     | Optional
5               | LongArrivee        | Number       | Optional
6               | LargArrivee        | Number       | Optional
7               | DdhhSysEntree      | DateTime     | Optional
8               | NomCapitaine       | String       | Optional
9               | TAirMax            | Number       | Optional
10              | TEauArrivee        | Number       | Optional
11              | DdhhSortie         | DateTime     | Optional
12              | DdhhSysSortie      | DateTime     | Optional
13              | LargSortie         | Number       | Optional
14              | LongSortie         | Number       | Optional
15              | TEauSortie         | Number       | Optional
16              | NumPasse           | Long         | Optional
17              | NDecEnt            | Long         | Optional
18              | Sortie             | Boolean      | Optional
19              | NDecSor            | Long         | Optional
20              | Mgnue              | Number       | Optional
21              | Mgnus              | Number       | Optional
22              | DdhhEtd            | DateTime     | Optional
23              | (skipped)          | -            | -
24              | TypescCode         | String       | Optional
25              | PosteCode          | String       | Optional
26              | PosteQuaiCode      | String       | Optional
27              | (skipped)          | -            | -
28              | PortNumProvenance  | String       | Optional
29              | PortNumPortLointain| String       | Optional
30              | DdhhFop            | DateTime     | Optional
31              | Cabs               | Long         | Optional
32              | Cabe               | Long         | Optional
33              | Tgr                | Number       | Optional
34              | Cport              | String       | Optional
35              | DdhhTgr            | DateTime     | Optional
```

## How to Fix

### Option 1: Get Sample File from Team
Ask your project manager or backend team for a sample Excel file that works:
- They should have a template with correct columns and structure
- Use this as reference for your import files

### Option 2: Create Proper File Format
1. Open Excel
2. Create columns in the exact order shown above
3. Add header row (row 1) with column names
4. Add data starting from row 2
5. Make sure columns 0-2 (PR_CODE, PR_AN, PORT_NUM) are **never empty**
6. Save as `.xlsx` (Excel format)
7. Try importing

### Option 3: Check Your Current File
If you have a sample file, open it and verify:
- [ ] Has at least 36 columns
- [ ] First column (A) is PR_CODE
- [ ] Second column (B) is PR_AN  
- [ ] Third column (C) is PORT_NUM
- [ ] Row 1 contains headers
- [ ] Data starts at row 2
- [ ] Columns 0-2 are not empty for any data rows
- [ ] Date fields use format: dd-MM-yy (e.g., 15-07-24)

## Backend Improvements Made

Now when you import an invalid file, instead of getting "500 Server Error", you'll get:

```
Format de fichier invalide : Le fichier doit contenir au minimum 36 colonnes. 
Colonnes trouvées: 10
```

Or:

```
Erreur de structure du fichier : colonnes manquantes à la ligne 2
```

This tells you exactly what's wrong!

## Testing the Fix

1. **Restart the backend** (if it's running):
   ```
   mvn spring-boot:run
   ```

2. Try importing your file again

3. Now you should get a **descriptive error message** explaining what's wrong with the file format

## CSV/TXT File Format

For `.csv` or `.txt` files:
- Same 36+ columns required
- Semicolon-separated (`;`)
- First row: headers
- Subsequent rows: data

Example:
```
PR_CODE;PR_AN;PORT_NUM;DdArrRade;...
ABC123;2024;001;15-07-24;...
XYZ789;2024;002;20-07-24;...
```

## Next Steps

1. Ask your team for a **sample import file** template
2. Or create a file following the structure above
3. **Restart the backend** to apply the error handling improvements
4. Try importing again
5. The error message should now tell you **exactly** what's wrong

If you still get an error, share:
- ❌ The error message from the browser
- ❌ The first few rows of your Excel file (without sensitive data)
- ❌ Number of columns in your file

Then we can fix the issue!
