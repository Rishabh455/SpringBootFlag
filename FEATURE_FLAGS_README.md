# Spring PetClinic Feature Flags Management

This document provides comprehensive API endpoints and instructions for managing feature flags in the Spring PetClinic application.

## Overview

The Spring PetClinic application uses a feature flag system to control access to key functionalities:
- **Add New Pet** (`add-pet-feature`)
- **Add Visit** (`add-visit-feature`)
- **Owner Search** (`owner-search-feature`)

---

## Base URL

```
http://localhost:8080/api/feature-flags
```

---

## Feature Flags

### 1. Add New Pet Feature
- **Flag Name**: `add-pet-feature`
- **Description**: Enable/disable the ability to add new pets
- **Default ID**: 1

### 2. Add Visit Feature
- **Flag Name**: `add-visit-feature`
- **Description**: Enable/disable the ability to add visits for pets
- **Default ID**: 3

### 3. Owner Search Feature
- **Flag Name**: `owner-search-feature`
- **Description**: Enable/disable the ability to search for owners
- **Default ID**: 2

---

## API Endpoints

### 1. Get All Feature Flags

**Endpoint**: `GET /api/feature-flags`

**Description**: Retrieve all feature flags in the system

**Command**:
```bash
curl -X GET http://localhost:8080/api/feature-flags
```

**PowerShell**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags" `
  -Method GET `
  -UseBasicParsing
```

**Response**:
```json
[
  {
    "id": 1,
    "name": "add-pet-feature",
    "enabled": true,
    "description": "Enable add new pet functionality",
    "globallyDisabled": false,
    "rolloutPercentage": 0,
    "whitelistUsers": [],
    "blacklistUsers": [],
    "createdAt": "2026-02-08T17:00:45.4881171",
    "updatedAt": "2026-02-08T17:00:45.4881171"
  },
  {
    "id": 2,
    "name": "owner-search-feature",
    "enabled": true,
    "description": "Enable owner search functionality",
    "globallyDisabled": false,
    "rolloutPercentage": 0,
    "whitelistUsers": [],
    "blacklistUsers": [],
    "createdAt": "2026-02-08T17:00:45.4881171",
    "updatedAt": "2026-02-08T17:00:45.4881171"
  },
  {
    "id": 3,
    "name": "add-visit-feature",
    "enabled": true,
    "description": "Enable add visit functionality",
    "globallyDisabled": false,
    "rolloutPercentage": 0,
    "whitelistUsers": [],
    "blacklistUsers": [],
    "createdAt": "2026-02-08T17:00:45.4881171",
    "updatedAt": "2026-02-08T17:00:45.4881171"
  }
]
```

---

### 2. Get Feature Flag by Name

**Endpoint**: `GET /api/feature-flags/name/{name}`

**Description**: Retrieve a specific feature flag by its name

#### Get Add Pet Feature Status
```bash
curl -X GET http://localhost:8080/api/feature-flags/name/add-pet-feature
```

**PowerShell**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/name/add-pet-feature" `
  -Method GET `
  -UseBasicParsing
```

#### Get Add Visit Feature Status
```bash
curl -X GET http://localhost:8080/api/feature-flags/name/add-visit-feature
```

#### Get Owner Search Feature Status
```bash
curl -X GET http://localhost:8080/api/feature-flags/name/owner-search-feature
```

---

### 3. Enable/Disable Feature Flags

**Endpoint**: `PUT /api/feature-flags/{id}`

**Description**: Update an existing feature flag to enable or disable it

---

## Enable All Features

### Enable Add Pet Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add-pet-feature",
    "enabled": true,
    "description": "Enable add new pet functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "add-pet-feature"
    enabled = $true
    description = "Enable add new pet functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

### Enable Owner Search Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/2 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "owner-search-feature",
    "enabled": true,
    "description": "Enable owner search functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "owner-search-feature"
    enabled = $true
    description = "Enable owner search functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/2" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

### Enable Add Visit Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/3 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add-visit-feature",
    "enabled": true,
    "description": "Enable add visit functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "add-visit-feature"
    enabled = $true
    description = "Enable add visit functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/3" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

## Disable All Features

### Disable Add Pet Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add-pet-feature",
    "enabled": false,
    "description": "Disable add new pet functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "add-pet-feature"
    enabled = $false
    description = "Disable add new pet functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

### Disable Owner Search Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/2 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "owner-search-feature",
    "enabled": false,
    "description": "Disable owner search functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "owner-search-feature"
    enabled = $false
    description = "Disable owner search functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/2" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

### Disable Add Visit Feature

**cURL**:
```bash
curl -X PUT http://localhost:8080/api/feature-flags/3 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "add-visit-feature",
    "enabled": false,
    "description": "Disable add visit functionality"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "add-visit-feature"
    enabled = $false
    description = "Disable add visit functionality"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/3" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

## Enable/Disable All Three Features at Once

### Enable All (PowerShell)

```powershell
# Enable add-pet-feature
$body1 = @{ name = "add-pet-feature"; enabled = $true; description = "Enable add new pet functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" -Method PUT -ContentType "application/json" -Body $body1 -UseBasicParsing | Select-Object StatusCode

# Enable owner-search-feature
$body2 = @{ name = "owner-search-feature"; enabled = $true; description = "Enable owner search functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/2" -Method PUT -ContentType "application/json" -Body $body2 -UseBasicParsing | Select-Object StatusCode

# Enable add-visit-feature
$body3 = @{ name = "add-visit-feature"; enabled = $true; description = "Enable add visit functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/3" -Method PUT -ContentType "application/json" -Body $body3 -UseBasicParsing | Select-Object StatusCode
```

### Disable All (PowerShell)

```powershell
# Disable add-pet-feature
$body1 = @{ name = "add-pet-feature"; enabled = $false; description = "Disable add new pet functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" -Method PUT -ContentType "application/json" -Body $body1 -UseBasicParsing | Select-Object StatusCode

# Disable owner-search-feature
$body2 = @{ name = "owner-search-feature"; enabled = $false; description = "Disable owner search functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/2" -Method PUT -ContentType "application/json" -Body $body2 -UseBasicParsing | Select-Object StatusCode

# Disable add-visit-feature
$body3 = @{ name = "add-visit-feature"; enabled = $false; description = "Disable add visit functionality" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/3" -Method PUT -ContentType "application/json" -Body $body3 -UseBasicParsing | Select-Object StatusCode
```

---

## Create New Feature Flag

**Endpoint**: `POST /api/feature-flags`

**Description**: Create a new feature flag

**cURL**:
```bash
curl -X POST http://localhost:8080/api/feature-flags \
  -H "Content-Type: application/json" \
  -d '{
    "name": "new-feature-name",
    "enabled": true,
    "description": "Description of the feature"
  }'
```

**PowerShell**:
```powershell
$body = @{
    name = "new-feature-name"
    enabled = $true
    description = "Description of the feature"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags" `
  -Method POST `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

---

## Delete Feature Flag

**Endpoint**: `DELETE /api/feature-flags/{id}`

**Description**: Delete an existing feature flag

**cURL**:
```bash
curl -X DELETE http://localhost:8080/api/feature-flags/1
```

**PowerShell**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" `
  -Method DELETE `
  -UseBasicParsing
```

---

## Evaluate Feature Flag

**Endpoint**: `GET /api/feature-flags/evaluate`

**Description**: Evaluate if a feature is enabled for a specific user

**Parameters**:
- `name` (required): Feature flag name
- `user` (required): User identifier

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/feature-flags/evaluate?name=add-pet-feature&user=john_doe"
```

**PowerShell**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/evaluate?name=add-pet-feature&user=john_doe" `
  -Method GET `
  -UseBasicParsing
```

**Response**:
```json
{
  "flagName": "add-pet-feature",
  "user": "john_doe",
  "enabled": true
}
```

---

## Response Status Codes

| Status Code | Meaning |
|---|---|
| `200` | OK - Operation successful |
| `201` | Created - Feature flag created successfully |
| `204` | No Content - Deletion successful |
| `400` | Bad Request - Invalid request parameters |
| `404` | Not Found - Feature flag not found |
| `403` | Forbidden - Feature is disabled |
| `500` | Server Error - Internal server error |

---

## Common Response Structure

### Success Response
```json
{
  "id": 1,
  "name": "add-pet-feature",
  "enabled": true,
  "description": "Enable add new pet functionality",
  "globallyDisabled": false,
  "rolloutPercentage": 0,
  "whitelistUsers": [],
  "blacklistUsers": [],
  "createdAt": "2026-02-08T17:00:45.4881171",
  "updatedAt": "2026-02-08T17:00:45.4881171"
}
```

### Error Response
```json
{
  "timestamp": "2026-02-08T16:40:36.8578333",
  "status": 403,
  "error": "Forbidden",
  "message": "Feature 'add-pet-feature' is disabled.",
  "path": "/owners/new"
}
```

---

## Quick Reference Table

| Feature | Flag Name | Enable ID=1 | Disable ID=1 |
|---|---|---|---|
| Add Pet | `add-pet-feature` | `PUT /api/feature-flags/1` with `enabled: true` | `PUT /api/feature-flags/1` with `enabled: false` |
| Owner Search | `owner-search-feature` | `PUT /api/feature-flags/2` with `enabled: true` | `PUT /api/feature-flags/2` with `enabled: false` |
| Add Visit | `add-visit-feature` | `PUT /api/feature-flags/3` with `enabled: true` | `PUT /api/feature-flags/3` with `enabled: false` |

---

## Notes

- All requests should include the `Content-Type: application/json` header for POST and PUT operations
- Feature flags are persisted in the database
- Changes take effect immediately after the API call
- When a feature is disabled, users will receive a 403 Forbidden error when trying to access that functionality
- The feature flag system uses AOP (Aspect-Oriented Programming) to intercept method calls decorated with `@FeatureToggle` annotation

---

## Troubleshooting

### Feature Returns 403 Forbidden
The feature flag is disabled. Use the appropriate PUT endpoint to enable it.

### Feature Not Found
The flag doesn't exist yet. Create it using the POST endpoint with the correct flag name.

### Application Not Responding
Ensure the Spring PetClinic application is running on `http://localhost:8080`

---

**Last Updated**: 2026-02-08
