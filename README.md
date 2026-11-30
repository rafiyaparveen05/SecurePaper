# SecurePaper

**Tamper-proof exam paper distribution using AES-256, Shamir's Secret Sharing and a hash-chained audit trail.**

> Trust the mathematics, not one person.

SecurePaper is a secure backend system that makes exam paper leaks technically hard. The question paper is encrypted the moment it is uploaded, the decryption key is split among several officials, and nothing can be decrypted before the exam time. Every action is recorded in a tamper-evident audit log.

This is a security-engineering project, not an AI project. Every step can be explained mathematically.

---

## Table of Contents

1. [The Problem](#the-problem)
2. [Our Solution](#our-solution)
3. [How It Works](#how-it-works)
4. [Core Concepts](#core-concepts)
5. [Tech Stack](#tech-stack)
6. [Project Structure](#project-structure)
7. [Getting Started](#getting-started)
8. [Demo Scenarios](#demo-scenarios)
9. [Team and Work Division](#team-and-work-division)
10. [Business Plan Summary](#business-plan-summary)
11. [Limitations](#limitations)
12. [Future Scope](#future-scope)

---

## The Problem

Paper leaks (for example NEET-UG 2024 and several state recruitment and board exams) force re-exams, waste students' preparation, cost the government extra money and destroy public trust.

**Root cause: a single point of failure.** The question paper sits with press or centre staff. One insider has full access, alone, at any time. One dishonest person is enough to cause a leak.

| Existing method | Weakness |
|---|---|
| Sealed boxes and custody | An insider can open and reseal |
| Password-protected PDF | Anyone with the password can open it at any time |
| CCTV at the printing press | Detects after the fact, does not prevent |

## Our Solution

1. **Encrypt**: the paper is locked with AES-256 as soon as it is uploaded.
2. **Split the key**: the key is divided into 5 shares using Shamir's Secret Sharing. Any 3 shares rebuild it, and 2 shares reveal nothing.
3. **Time-lock and audit**: the server refuses decryption before exam time, and every action is logged in a hash chain.

Think of a bank locker that needs two keys: nobody opens it alone.

## How It Works

**Before the exam**

1. Admin logs in securely and uploads the paper.
2. The paper is encrypted with AES-256 using a random key.
3. The key is split into 5 shares, one per official.

**On exam day**

1. Officials log in with password + OTP.
2. At least 3 officials submit their shares.
3. The server checks the exam time against its trusted clock.
4. If the time is reached and 3 valid shares are present, the key is rebuilt and the paper is decrypted and released.
5. Every step is written to the audit log.

## Core Concepts

- **AES-256**: a fast symmetric cipher that is safe for large files. Only the small key needs protecting, not the whole paper.
- **Shamir's Secret Sharing (3 of 5)**: the key is hidden in a polynomial and each official holds one point on it. Three points rebuild the curve, two points give zero information. This is mathematically proven.
- **Time-lock**: the server refuses decryption until the exam time, even if all shares are present. The time is checked against a trusted server clock.
- **Hash-chained audit trail**: each log entry stores the hash of the previous entry. Editing any old record breaks every later hash, so tampering is detected. A blockchain is not used because this is a single-organization system and a hash chain is enough.

```
Entry 1: Paper uploaded    hash = H1
Entry 2: Official login    prev = H1, hash = H2
Entry 3: Share submitted   prev = H2, hash = H3
```

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot (Java) |
| Security | Spring Security, JWT, OTP |
| Cryptography | Java JCA, BouncyCastle, Shamir library |
| Database | PostgreSQL |
| Time-lock | Quartz / `@Scheduled` |
| Analytics and reports | Python (pandas) for audit-log analysis and dashboards |
| Deployment | Docker |

## Project Structure

Suggested layout (adjust to match the actual code):

```
securepaper/
├── backend/                  # Spring Boot application
│   ├── auth/                 # login, JWT, OTP
│   ├── crypto/               # AES-256, Shamir split/combine
│   ├── exam/                 # paper upload, exam schedule, share submission
│   ├── timelock/             # exam-time check and scheduler
│   ├── audit/                # hash-chained audit log + verification
│   └── resources/            # application.yml, DB migrations
├── analytics/                # audit-log analysis, reports, dashboards
├── docs/                     # decks, diagrams, screenshots
│   ├── SecurePaper_Project_Deck.pptx
│   └── SecurePaper_Business_Plan.pptx
├── docker-compose.yml
└── README.md
```

## Getting Started

### Prerequisites

- Java 17+
- Maven or Gradle
- PostgreSQL
- Docker and Docker Compose (optional, recommended)

### Run with Docker

```bash
git clone <repo-url>
cd securepaper
docker-compose up --build
```

### Run locally

```bash
# 1. Create the database
createdb securepaper

# 2. Configure backend/src/main/resources/application.yml
#    (DB url, username, password, JWT secret, OTP settings)

# 3. Start the backend
cd backend
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080` by default.

> Update the commands above once the real build setup is final.

## Demo Scenarios

| Test | Input | Expected result |
|---|---|---|
| 1 | 2 shares submitted | Decryption fails, the key cannot be rebuilt |
| 2 | 3 shares, before exam time | Blocked by the time-lock |
| 3 | 3 shares, after exam time | Paper decrypts and the action is logged |

Screenshots of each case go in `docs/screenshots/`.

## Team and Work Division

| Member | Role | Responsibilities |
|---|---|---|
| **Rafiya** | Backend (security core) | AES-256 encryption and decryption, Shamir's Secret Sharing (split and combine), time-lock logic, decryption flow end to end |
| **Chandrakant** | Backend (platform) | Spring Boot project setup, Spring Security + JWT + OTP login, REST APIs, PostgreSQL schema, hash-chained audit log, Docker setup |
| **Bhumika** | Data analytics | Audit-log analysis and reports (suspicious patterns such as repeated failed logins or early decryption attempts), dashboard, test data and demo scenarios, market size, pricing, cost and break-even numbers for the business plan |

**Shared:** documentation, demo screenshots, testing, presentation.

**How we work together**

- Rafiya and Chandrakant agree on the API contract early (upload, submit-share, decrypt, audit endpoints).
- The audit log is the bridge: Chandrakant writes entries, Rafiya's modules emit events into it, Bhumika reads and analyses it.
- Use feature branches and pull requests. Another member reviews before merging to `main`.

## Business Plan Summary

SecurePaper is also planned as a startup. Full details are in `docs/SecurePaper_Business_Plan.pptx`.

- **Customers:** universities and state boards, recruitment commissions, entrance exam agencies, private exam organisations. First pilot: one university's internal exams.
- **Product:** one platform with three modules: Secure Vault, Exam-day Console, Audit and Reports.
- **Revenue:** per-exam fee, annual subscription (main income), setup and training, support contract.
- **Edge over competitors:** key splitting, time-lock and tamper-proof log together in one affordable, explainable system.
- **Roadmap:** Pilot, First paying clients, State level, National.

## Limitations

- A leak after decryption, such as a photo of the paper, is not stopped.
- The time check depends on the server clock.
- This is a prototype, not production-grade key storage.

## Future Scope

- Unique watermark per exam centre to trace leaks to their source.
- HSM integration for hardware key protection.
- Mobile app for officials with biometric login.

## Project Info

- **Guide:** Miss Vaishali Mogha
- **College:** Dronacharya Group Of Institution, Greater Noida
- **License:** MIT
