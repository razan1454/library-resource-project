# Library Resource Booking & Reservation Queue API

## Overview
A Spring Boot REST API for managing library resource borrowing with a FIFO waitlist
and automatic reservation expiry chain.

## Tech Stack
- Java 17
- Spring Boot 3.5.3
- Spring Data JPA + Hibernate
- H2 File-mode Database
- Lombok
- Maven

## How to Run
1. Clone or unzip the project
2. Open in IntelliJ IDEA
3. Run `LibraryapiApplication.java`
4. Server starts at `http://localhost:8080`
5. H2 Console: `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:file:./librarydb`
    - Username: `sa`
    - Password: (leave empty)

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/resources | Create a resource |
| POST | /api/employees | Create an employee |
| POST | /api/resources/{id}/borrow | Borrow or auto-join waitlist |
| POST | /api/resources/{id}/return | Return a borrowed copy |
| GET | /api/resources/{id}/waitlist | View waitlist in order |
| DELETE | /api/resources/{id}/waitlist/{employeeId} | Leave waitlist voluntarily |
| POST | /api/reservations/{id}/claim | Claim a pending reservation |
| POST | /api/reservations/process-expired | Process expired reservations |
| GET | /api/employees/{id}/activity | View employee borrows & reservations |

1.Test 1 — Create resource
POST http://localhost:8080/api/resources
{"title": "Clean Code", "type": "BOOK", "totalCopies": "1"}

{
"id": 1,
"title": "Clean Code",
"type": "BOOK",
"totalCopies": 1,
"availableCopies": 1,
"createdAt": "2026-06-23T10:17:12.1888746"
}

2.Test 2 — Create Alice
POST http://localhost:8080/api/employees
{"name": "Alice", "email": "alice@test.com"}

{
"id": 1,
"name": "Alice",
"email": "alice@test.com",
"createdAt": "2026-06-23T10:18:54.9101828"
}

3.Test 3 — Create Bob
POST http://localhost:8080/api/employees
{"name": "Bob", "email": "bob@test.com"}

{
"id": 2,
"name": "Bob",
"email": "bob@test.com",
"createdAt": "2026-06-23T10:20:32.6253233"
}


4.Test 4 — Create Charlie
POST http://localhost:8080/api/employees
{"name": "Charlie", "email": "charlie@test.com"}

{
"id": 3,
"name": "Charlie",
"email": "charlie@test.com",
"createdAt": "2026-06-23T10:21:43.7711566"
}


5.Test 5 — Alice borrows
POST http://localhost:8080/api/resources/1/borrow
{"employeeId": 1}

Resource borrowed successfully

6.Test 6 — Bob borrows
POST http://localhost:8080/api/resources/1/borrow
{"employeeId": 2}

No copies available. Added to waitlist at position 1

7.Test  7 - Alic try to borrow again
POST http://localhost:8080/api/resources/1/borrow
{"employeeId": 1}

"error": "Employee already holds this resource"

8.Test 8 - check the waitlist
GET http://localhost:8080/api/resources/1/waitlist

{
"id": 2,
"employee": {
"id": 3,
"name": "Charlie",
"email": "charlie@test.com",
"createdAt": "2026-06-23T10:21:43.771157"
},
"resource": {
"id": 1,
"title": "Clean Code",
"type": "BOOK",
"totalCopies": 1,
"availableCopies": 0,
"createdAt": "2026-06-23T10:17:12.188875"
},
"position": 2,
"joinedAt": "2026-06-23T10:41:12.992153",
"status": "WAITING"
}
]

9.Test 9 - Alice return
POST http://localhost:8080/api/resources/1/return
{"employeeId": 1}
Resource returned successfully


10.Test 10 - Process expired
POST http://localhost:8080/api/reservations/process-expired
Processed 1 expired reservation(s)

11.Test 11 - Charlie claims
POST http://localhost:8080/api/reservations/2/claim
{"employeeId": 3}
Reservation claimed successfully

12.Test 12 — Charlie tries to claim Bob's expired one
POST http://localhost:8080/api/reservations/1/claim
{"employeeId": 3}
"error": "Reservation is no longer active"

13.Test 13 - Charlie's activity
GET http://localhost:8080/api/employees/3/activity

    {
    "pendingReservations": [],
    "activeBorrows": [],
    "employee": {
    "id": 3,
    "name": "Charlie",
    "email": "charlie@test.com",
    "createdAt": "2026-06-23T10:21:43.771157"
    }
    }

14.Test 14 - Wrong employee tries to return
POST http://localhost:8080/api/resources/1/return
{"employeeId": 1}
{ "error": "No active borrow found for this employee" }


15.Test 15 - Add new employee "Dave "
    POST http://localhost:8080/api/employees
    {"name": "Dave", "email": "dave@test.com"}
 
then:
DELETE http://localhost:8080/api/resources/1/waitlist/4
Removed from waitlist



## Business Rules
- Employee cannot borrow a resource they already hold → 409
- Employee cannot join the same waitlist twice → 409
- Only the borrower can return their own copy → 409
- Only the reserved employee can claim their reservation → 409
- Waitlist is strictly FIFO — whoever joined earliest is served first
- When a copy is returned and someone is waiting, a 24-hour reservation
  is created for the first person in line
- When a reservation expires unclaimed, it automatically cascades to the
  next person in the waitlist
- This chain repeats until someone claims or the waitlist is empty

## Assumptions Made
- Reservation window is 24 hours
- No authentication required
- The process-expired endpoint must be called to trigger expiry processing
  (acceptable pattern for a 2-day build — documented here as required)
- An employee can borrow multiple different resources simultaneously
- available_copies is derived from total_copies minus active borrows

## Database Schema

### employees
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT | PK |
| name | VARCHAR | not null |
| email | VARCHAR | not null, unique |
| created_at | TIMESTAMP | |

### resources
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT | PK |
| title | VARCHAR | not null |
| type | ENUM | BOOK / EQUIPMENT / AV_KIT |
| total_copies | INT | not null |
| available_copies | INT | not null |
| created_at | TIMESTAMP | |

### borrows
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT | PK |
| employee_id | BIGINT | FK → employees |
| resource_id | BIGINT | FK → resources |
| borrowed_at | TIMESTAMP | |
| returned_at | TIMESTAMP | null = still active |

### waitlist_entries
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT | PK |
| employee_id | BIGINT | FK → employees |
| resource_id | BIGINT | FK → resources |
| position | INT | FIFO order |
| joined_at | TIMESTAMP | |
| status | ENUM | WAITING / RESERVED / CANCELLED |

### reservations
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT | PK |
| waitlist_entry_id | BIGINT | FK → waitlist_entries |
| employee_id | BIGINT | FK → employees |
| resource_id | BIGINT | FK → resources |
| created_at | TIMESTAMP | |
| expires_at | TIMESTAMP | 24hrs from creation |
| status | ENUM | PENDING / CLAIMED / EXPIRED |

## How the Expiry Chain Works
1. Alice returns a book
2. System finds Bob at position 1 in waitlist
3. Bob's waitlist entry → RESERVED
4. Reservation created for Bob with 24hr window
5. Bob doesn't claim in time
6. POST /api/reservations/process-expired is called
7. Bob's reservation → EXPIRED, Bob's entry → CANCELLED
8. System finds Charlie at position 2 (now first WAITING)
9. New reservation created for Charlie
10. Charlie claims → CLAIMED, Charlie's entry → CANCELLED
11. Charlie now has active borrow"# library-resource-project" 
