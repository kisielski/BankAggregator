# BankAggregator

Banking aggregator API that organizes funds transactions.

## Quick Start

### Prerequisites
- Docker
- Docker Compose

### Running the Application

```bash
docker-compose up -d
```

This starts:
- API: http://localhost:8080
- MongoDB: localhost:27017
- Mongo Express (DB UI): http://localhost:8081 (admin/pass)

### Building and Running

```bash
# Rebuild and start
docker-compose down && docker-compose build --no-cache app && docker-compose up -d

# Or just restart with existing build
docker-compose down && docker-compose up -d
```

### Debugging

The app exposes port 5005 for remote debugging. Connect your IDE debugger to `localhost:5005`.

---

## API Endpoints

### Import CSV

Import transactions from a CSV file.

**Endpoint:** `POST /api/transactions/import`

**Request:** `multipart/form-data`
- `file`: CSV file

**Response:**
```json
{
  "batchId": "uuid",
  "status": "PROCESSING|COMPLETED|FAILED",
  "processedRows": 0,
  "totalSaved": 0,
  "errorMessage": null,
  "createdAt": "2024-01-01T00:00:00Z",
  "updatedAt": "2024-01-01T00:00:00Z"
}
```

**Example:**
```bash
curl -X POST -F "file=@transactions.csv" http://localhost:8080/api/transactions/import
```

### Check Import Status

Get the status of a previously submitted import.

**Endpoint:** `GET /api/transactions/import/{batchId}/status`

**Response:** Same as import response

**Example:**
```bash
curl http://localhost:8080/api/transactions/import/d1da8e90-4bb6-4ded-8768-ea491135b9df/status
```

### Get Statistics

Get transaction statistics grouped by category, month, or IBAN.

**Endpoint:** `GET /api/transactions/stats`

**Query Parameters:**
- `groupBy`: `category` | `month` | `iban` (default: `category`)
- `category`: Filter by category (optional)
- `iban`: Filter by IBAN (optional)
- `month`: Filter by month (1-12, optional)
- `year`: Filter by year (optional)

**Response:**
```json
[
  {
    "group": "Groceries",
    "totalAmount": 1500.00,
    "transactionCount": 10
  }
]
```

**Examples:**

All categories:
```bash
curl "http://localhost:8080/api/transactions/stats?groupBy=category"
```

By month:
```bash
curl "http://localhost:8080/api/transactions/stats?groupBy=month&year=2024&month=1"
```

By IBAN:
```bash
curl "http://localhost:8080/api/transactions/stats?groupBy=iban&iban=PL111111111111111111111111"
```

---

## CSV Format

Expected CSV columns:
```
iban,date,currency,category,amount
PL111111111111111111111111,2024-01-15,PLN,Groceries,150.50
DE222222222222222222222222,2024-01-16,EUR,Salary,2500.00
```

**Fields:**
- `iban`: Account number (required)
- `date`: Date in YYYY-MM-DD format (required)
- `currency`: 3-letter currency code (required)
- `category`: Transaction category (required)
- `amount`: Transaction amount (required)

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| MONGODB_HOST | mongodb | MongoDB host |
| MONGODB_PORT | 27017 | MongoDB port |
| MONGODB_DATABASE | bank_db | Database name |
| MONGODB_USERNAME | | Database username |
| MONGODB_PASSWORD | | Database password |
| MONGODB_AUTH_DATABASE | admin | Auth database |
