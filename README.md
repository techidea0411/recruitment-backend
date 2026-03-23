# Recruitment Management System (ATS)

A production-grade Applicant Tracking System built with Spring Boot 3 and Angular 20.

## Architecture Overview

```
hrm/
├── recruitment-backend/     # Spring Boot 3 REST API
├── recruitment-frontend/    # Angular 20 SPA
├── docker-compose.yml       # Full stack deployment
└── .env.example             # Environment variables template
```

## Tech Stack

### Backend
- **Java 21** + **Spring Boot 3.3**
- Spring Security + JWT (jjwt 0.12)
- Spring Data JPA + Hibernate + PostgreSQL
- Flyway database migrations
- MapStruct DTO mapping
- Lombok
- Spring Mail (email notifications)
- Logback logging

### Frontend
- **Angular 20** (standalone components)
- Angular Signals
- PrimeNG 19 UI components
- TailwindCSS 4
- Angular Router (lazy loading)
- RxJS + HTTP interceptors

## User Roles

| Role | Capabilities |
|------|-------------|
| **Admin** | User management, all jobs, all applications, dashboards |
| **Recruiter** | Create/manage jobs, view applicants, pipeline management, schedule interviews |
| **Candidate** | Browse jobs, apply, track application status, manage profile |

## Application Modules

- **Authentication** - Register, Login, JWT, Refresh tokens, Password reset, Email verification
- **Job Management** - Create, publish, manage job postings
- **Application Pipeline** - Kanban board with stages: Applied → Screening → Interview → Technical Test → Offer → Hired
- **Interview Scheduling** - Phone, Video, Onsite interviews with feedback
- **Candidate Profiles** - Resume upload, skills, education, experience
- **Notifications** - In-app + email notifications
- **Dashboards** - Analytics for admin and recruiters

## Getting Started

### Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 22+
- PostgreSQL 16+ (or Docker)

### Quick Start with Docker

```bash
# Copy environment config
cp .env.example .env

# Start all services
docker-compose up --build

# Access:
# Frontend: http://localhost
# Backend API: http://localhost:8080/api/v1
# Default admin: admin@recruitment.com / Admin@123
```

### Local Development

**Backend:**
```bash
cd recruitment-backend

# Create database
createdb recruitment_db

# Run (Flyway will auto-migrate)
mvn spring-boot:run
```

**Frontend:**
```bash
cd recruitment-frontend
npm install
npm start
# Access: http://localhost:4200
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login |
| POST | `/api/v1/auth/refresh-token` | Refresh JWT |
| POST | `/api/v1/auth/forgot-password` | Request password reset |
| POST | `/api/v1/auth/reset-password` | Reset password |
| GET | `/api/v1/auth/verify-email?token=` | Verify email |

### Jobs
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/v1/jobs/public` | None | Browse published jobs |
| GET | `/api/v1/jobs/public/:id` | None | Job details |
| POST | `/api/v1/jobs` | Recruiter/Admin | Create job |
| PUT | `/api/v1/jobs/:id` | Recruiter/Admin | Update job |
| PUT | `/api/v1/jobs/:id/publish` | Recruiter/Admin | Publish job |
| DELETE | `/api/v1/jobs/:id` | Recruiter/Admin | Delete job |

### Applications
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/applications` | Candidate | Apply to job |
| GET | `/api/v1/applications/my` | Candidate | My applications |
| GET | `/api/v1/applications/job/:jobId` | Recruiter | Job applications |
| PUT | `/api/v1/applications/:id/stage` | Recruiter | Move pipeline stage |

### Interviews
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/interviews` | Recruiter | Schedule interview |
| PUT | `/api/v1/interviews/:id/feedback` | Recruiter | Add feedback |

### Dashboard
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/v1/dashboard/admin` | Admin | Admin metrics |
| GET | `/api/v1/dashboard/recruiter` | Recruiter | Recruiter metrics |

## Project Structure

### Backend
```
src/main/java/com/company/recruitment/
├── config/          # SecurityConfig, WebConfig, AppConfig
├── controller/      # 9 REST controllers
├── dto/             # 28 DTOs
├── entity/          # 12 JPA entities
├── enums/           # 8 enums
├── exception/       # GlobalExceptionHandler + custom exceptions
├── mapper/          # 8 MapStruct mappers
├── repository/      # 10 JPA repositories
├── security/        # JWT + Spring Security
├── service/         # 10 service interfaces
│   └── impl/        # 10 service implementations
└── util/            # FileStorageUtil, SecurityUtil
```

### Frontend
```
src/app/
├── core/
│   ├── guards/          # authGuard, roleGuard
│   ├── interceptors/    # authInterceptor (JWT + refresh)
│   ├── models/          # TypeScript interfaces
│   └── services/        # 8 HTTP services
├── features/
│   ├── auth/            # Login, Register, ForgotPassword, ResetPassword
│   ├── dashboard/       # Admin + Recruiter dashboards
│   ├── jobs/            # Job list, detail, create/edit form
│   ├── applications/    # Application list, detail
│   ├── pipeline/        # Kanban drag-and-drop board
│   ├── interviews/      # Interview scheduling + feedback
│   ├── candidates/      # Candidate search + profile
│   ├── profile/         # Self-profile management
│   ├── admin/           # User management
│   └── notifications/   # Notification center
└── layout/              # Main shell with navigation
```

## Database Schema

11 tables: `users`, `roles`, `user_roles`, `candidate_profiles`, `recruiter_profiles`, `jobs`, `applications`, `interviews`, `notifications`, `educations`, `experiences`

## Security

- BCrypt password hashing
- JWT access tokens (15 min) + refresh tokens (7 days)
- Role-based access control (`@PreAuthorize`)
- CORS configuration
- File upload type/size validation
- Input validation on all endpoints

## Production Deployment

1. Set strong `JWT_SECRET` (256+ bit)
2. Configure real SMTP credentials for email
3. Use environment variables for all secrets (`.env`)
4. Mount a persistent volume for `/app/uploads`
5. Use HTTPS (configure SSL in nginx.conf)
6. Set up PostgreSQL backups

## Default Admin Credentials

```
Email: admin@recruitment.com
Password: Admin@123
```
