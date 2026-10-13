# AXO-G CRM: REST API Reference

REST API catalog for the AXO-G contractor-lead CRM: a Spring Boot backend serving the admin web panel, the contractor mobile app and the public portal.

- **Total endpoints:** 123 (60 GET, 40 POST, 20 PUT, 3 DELETE)
- **Interactive docs (when running locally):** `http://localhost:8080/swagger-ui.html`
- **Full sortable list:** see `AXO-G_API_Catalog.xlsx`

## Contents

1. [Access levels](#access-levels)
2. [Authentication](#1-authentication-apiauth)
3. [Public and registration](#2-public--registration-apipublic-apilocation)
4. [Contractor mobile app](#3-contractor-mobile-app-apicontractor)
5. [Admin: leads](#4-admin-lead-management-apiadminleads)
6. [Admin: contractors](#5-admin-contractor-management-apiadmincontractors)
7. [Admin: employees](#6-admin-employee-management-apiadminemployees)
8. [Admin: features and utilities](#7-admin-features--utilities)
9. [Security review notes](#security-review-notes)

## Access levels

| Level | Meaning |
|---|---|
| Public | No token needed |
| Public / Cookie | No bearer token; uses the HTTP-only refresh cookie |
| Authenticated | Any logged-in user (admin or employee) |
| Contractor | `ROLE_CONTRACTOR` |
| Admin | Admin / employee roles |
| Super Admin | `ROLE_SUPER_ADMIN` only |

Authenticated calls send `Authorization: Bearer <accessToken>`.

---

## 1. Authentication (`/api/auth/**`)

**AuthApiController** (admin)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/admin/login` | Public | Login with username/password; returns JWT access token, sets HTTP-only refresh cookie |
| GET | `/api/auth/me` | Authenticated | Current user's profile and assigned districts |
| POST | `/api/auth/refresh` | Public / Cookie | New access token via refresh token |
| POST | `/api/auth/logout` | Authenticated | Logout and blacklist current JWT |

**ContractorAuthController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/contractor/send-otp` | Public | Send login OTP via WhatsApp |
| POST | `/api/auth/contractor/verify-otp` | Public | Verify OTP; returns JWT |
| POST | `/api/auth/contractor/refresh` | Public | Refresh contractor session JWT |

## 2. Public & Registration (`/api/public/**`, `/api/location/**`)

**ContractorRegistrationController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/public/contractor/register/send-otp` | Public | WhatsApp OTP for new registration |
| POST | `/api/public/contractor/register` | Public | Registration details and KYC uploads (`multipart/form-data`) |

**LocationController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/location/states` | Public | Active states |
| GET | `/api/location/districts/{stateId}` | Public | Districts of a state |

**PublicApiController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/public/packages` | Public | Subscription packages for state and district |
| GET | `/api/public/contractors/search` | Public | Search by pincode, district, category or lat/lng |
| GET | `/api/public/contractors/{id}` | Public | Public contractor profile |
| GET | `/api/public/categories` | Public | Work categories |
| GET | `/api/public/stats` | Public | Landing page statistics |
| POST | `/api/public/inquiry/send-otp` | Public | Phone verification OTP for an inquiry |
| POST | `/api/public/inquiry` | Public | Submit customer inquiry (OTP verified) |
| GET | `/api/public/geocode` | Public | Geocode an address |
| GET | `/api/public/address-suggestions` | Public | Address autocomplete |
| GET | `/api/public/active-regions` | Public | Active regions / districts |
| POST | `/api/public/payment/create` | Public | Create Razorpay order for a subscription |
| POST | `/api/public/payment/verify` | Public | Verify Razorpay signature, activate subscription |
| POST | `/api/public/webhook/razorpay` | Public | Razorpay webhook listener |

**LeadBulkUploadController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/public/bulk-upload` | Public | Bulk import leads from `.xlsx` |

## 3. Contractor Mobile App (`/api/contractor/**`)

Controller: **ContractorAppController**. All endpoints require `ROLE_CONTRACTOR`.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/contractor/profile` | Profile, verification status, subscription details |
| POST | `/api/contractor/profile/update` | Update profile |
| POST | `/api/contractor/documents` | Upload Aadhaar, electric bill or profile picture |
| GET | `/api/contractor/subscription` | Active plan and days remaining |
| GET | `/api/contractor/packages` | Packages available in contractor's district |
| GET | `/api/contractor/notes` | Admin announcements for the district |
| GET | `/api/contractor/leads` | Assigned leads (customer phone hidden until accepted) |
| GET | `/api/contractor/leads/starred` | Active / engaged leads (CALLED, MEETING_FIXED, ...) |
| GET | `/api/contractor/leads/interested` | Leads marked interested |
| POST | `/api/contractor/leads/{assignmentId}/accept` | Accept lead (unmasks phone) |
| POST | `/api/contractor/leads/{assignmentId}/action` | Update action (CALLED, MEETING_FIXED, VISIT_FIXED, SITE_FINAL, ...) |
| POST | `/api/contractor/leads/{assignmentId}/reject` | Reject a lead assignment |
| POST | `/api/contractor/leads/{assignmentId}/mark-interested` | Toggle interested status |
| GET | `/api/contractor/assignments/{assignmentId}/messages` | Chat messages for an accepted lead |
| POST | `/api/contractor/assignments/{assignmentId}/messages` | Send chat message to admin |
| GET | `/api/contractor/notifications/messages` | In-app alerts for admin messages |
| PUT | `/api/contractor/notifications/messages/{messageId}/read` | Mark admin message as read |
| POST | `/api/contractor/fcm-token` | Register / update FCM device token |
| POST | `/api/contractor/payment/create` | Create Razorpay order for a package |
| POST | `/api/contractor/payment/verify` | Verify payment, activate plan |
| GET | `/api/contractor/payment/history` | Payment history |

## 4. Admin Lead Management (`/api/admin/leads/**`)

Controller: **LeadApiController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/admin/leads` | Admin | Filter and list leads (status, district, dates, search, pagination) |
| GET | `/api/admin/leads/counts` | Admin | Lead counts by status |
| GET | `/api/admin/leads/{id}` | Admin | Lead details |
| GET | `/api/admin/leads/check-mobile` | Admin | Duplicate mobile check |
| POST | `/api/admin/leads` | Admin | Create lead |
| PUT | `/api/admin/leads/{id}` | Admin | Update lead |
| DELETE | `/api/admin/leads/{id}` | Super Admin | Delete one lead |
| DELETE | `/api/admin/leads/bulk` | Super Admin | Bulk delete by ID list |
| PUT | `/api/admin/leads/{id}/status` | Admin | Update status and follow-up note |
| GET | `/api/admin/leads/{id}/history` | Admin | Status/audit history |
| POST | `/api/admin/leads/{id}/mark-interested` | Admin | Mark interested for a contractor |
| POST | `/api/admin/leads/{id}/assign` | Admin | Assign to contractor(s) |
| GET | `/api/admin/leads/{id}/contractors` | Admin | Smart-matching recommendations |
| GET | `/api/admin/leads/{id}/assignments` | Admin | Assignment history |
| PUT | `/api/admin/leads/assignments/{assignmentId}/recall` | Admin | Recall an assignment |
| PUT | `/api/admin/leads/assignments/{assignmentId}/priority` | Admin | Change assignment priority |
| GET | `/api/admin/leads/follow-ups` | Admin | Scheduled follow-ups |
| GET | `/api/admin/leads/follow-ups/overdue` | Admin | Overdue follow-ups |
| GET | `/api/admin/leads/admins` | Admin | Admins available for assignment |
| GET | `/api/admin/leads/work-tracking` | Admin | Daily employee work report |
| GET | `/api/admin/leads/assignments/{assignmentId}/messages` | Admin | Assignment chat messages |
| POST | `/api/admin/leads/assignments/{assignmentId}/messages` | Admin | Message a contractor |
| GET | `/api/admin/leads/messages/unread` | Admin | Unread contractor messages |
| PUT | `/api/admin/leads/messages/{messageId}/status` | Admin | Update message status (e.g. READ) |

## 5. Admin Contractor Management (`/api/admin/contractors/**`)

Controller: **ContractorApiController**

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/admin/contractors` | Admin | List with filters (search, district, status, category, pagination) |
| GET | `/api/admin/contractors/stats` | Admin | Active, pending, expired counts |
| GET | `/api/admin/contractors/{id}` | Admin | Full contractor profile |
| POST | `/api/admin/contractors` | Admin | Create contractor manually |
| PUT | `/api/admin/contractors/{id}` | Admin | Update contractor |
| PUT | `/api/admin/contractors/{id}/approve` | Admin | Approve registration |
| PUT | `/api/admin/contractors/{id}/reject` | Admin | Reject with reason |
| PUT | `/api/admin/contractors/{id}/not-register` | Admin | Mark as not registered |
| PUT | `/api/admin/contractors/{id}/grade` | Admin | Update rating / grade |
| PUT | `/api/admin/contractors/{id}/block` | Admin | Block account |
| PUT | `/api/admin/contractors/{id}/unblock` | Admin | Unblock account |
| PUT | `/api/admin/contractors/{id}/lazy-profile` | Admin | Flag incomplete profile |
| PUT | `/api/admin/contractors/{id}/subscription` | Admin | Manually activate/update subscription |
| GET | `/api/admin/contractors/{id}/subscriptions` | Admin | Subscription history |
| GET | `/api/admin/contractors/{id}/assignments` | Admin | Lead assignment history |
| POST | `/api/admin/contractors/{id}/payment/create` | Admin | Create Razorpay order for contractor |
| GET | `/api/admin/contractors/{id}/payment/history` | Admin | Payment history |
| POST | `/api/admin/contractors/{id}/documents` | Admin | Upload/update KYC documents |
| GET | `/api/admin/contractors/notes` | Admin | List contractor notes |
| POST | `/api/admin/contractors/notes` | Admin | Create a note |

## 6. Admin Employee Management (`/api/admin/employees/**`)

Controller: **EmployeeApiController**. Requires `ROLE_SUPER_ADMIN`.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/employees` | List with filters (search, role, isActive, pagination) |
| GET | `/api/admin/employees/stats` | Employee statistics |
| GET | `/api/admin/employees/{id}` | Employee details |
| POST | `/api/admin/employees` | Create employee / admin account |
| PUT | `/api/admin/employees/{id}` | Update employee |
| PUT | `/api/admin/employees/{id}/districts` | Assign states and districts |
| PUT | `/api/admin/employees/{id}/toggle` | Toggle active/inactive |
| GET | `/api/admin/employees/performance` | Performance KPI report |

## 7. Admin Features & Utilities

| Controller | Method | Endpoint | Access | Description |
|---|---|---|---|---|
| DashboardApiController | GET | `/api/admin/dashboard/stats` | Admin | Overview KPIs |
| InquiryAdminController | GET | `/api/admin/inquiries` | Admin | Public-portal inquiries |
| InquiryAdminController | GET | `/api/admin/inquiries/stats` | Admin | Inquiry statistics |
| SubscriptionPackageApiController | GET | `/api/admin/packages` | Admin | List packages for assigned regions |
| SubscriptionPackageApiController | POST | `/api/admin/packages` | Admin | Create package |
| SubscriptionPackageApiController | PUT | `/api/admin/packages/{id}` | Admin | Update package |
| SubscriptionPackageApiController | DELETE | `/api/admin/packages/{id}` | Admin | Delete package |
| AuditLogApiController | GET | `/api/admin/audit-logs` | Super Admin | Query audit trail |
| AuditLogApiController | GET | `/api/admin/audit-logs/stats` | Super Admin | Aggregated audit stats |
| AuditLogApiController | GET | `/api/admin/audit-logs/contractor/{id}` | Super Admin | Audit trail for a contractor |
| AdminPushTestApiController | POST | `/api/admin/push/test` | Admin | Diagnostic FCM push |
| AdminPushTestApiController | POST | `/api/admin/push/test-chat` | Admin | Simulated chat push |
| AdminNotificationApiController | GET | `/api/admin/notifications/unread` | Admin | Unread notifications (bell icon); also `/admin/notifications/unread` |
| AdminNotificationApiController | POST | `/api/admin/notifications/{id}/mark-read` | Admin | Mark one read; also `/admin/notifications/{id}/mark-read` |
| AdminNotificationApiController | POST | `/api/admin/notifications/mark-all-read` | Admin | Mark all read |
| AdminNotificationApiController | GET | `/api/admin/notifications/create-test` | Admin | Generate a test notification |
| AdminNotificationController | GET | `/admin/notifications/messages/unread` | Admin | Unread chat notifications (navbar) |
| AdminNotificationController | PUT | `/admin/notifications/messages/{messageId}/status` | Admin | Update chat notification status |
| SettingsApiController | GET | `/api/settings/system` | Admin | System configuration |
| SettingsApiController | POST | `/api/settings/system` | Admin | Update system configuration |
| SettingsApiController | GET | `/api/settings/profile` | Authenticated | Own profile |
| SettingsApiController | POST | `/api/settings/profile` | Authenticated | Update profile / change password |
| SettingsApiController | GET | `/api/settings/profile/performance` | Authenticated | Own performance KPIs |
| SettingsApiController | GET | `/api/settings/profile/performance/standing-helper` | Authenticated | Team standing |
| MetaApiController | GET | `/api/admin/meta/districts` | Admin | Distinct lead districts |

---

## Security review notes

Points to check against the code. These come from reading the catalog, not the source, so confirm before acting. The full list with suggested fixes is in the **Review Notes** sheet of the workbook.

1. **`POST /api/public/bulk-upload` is public.** Anyone can create leads. Require admin auth and limit file size and row count.
2. **Payments and webhook are public.** Take the amount from the package in the database, verify signatures on the server, and verify `X-Razorpay-Signature` on the raw webhook body. Make activation idempotent.
3. **OTP endpoints** (`send-otp` in auth, registration and inquiry) need rate limits, expiry, attempt limits and a resend cooldown, or WhatsApp costs and brute-force attempts will add up.
4. **`geocode` and `address-suggestions` are public proxies** to a paid map API. Rate limit and cache them.
5. **Public contractor profile** must return a trimmed DTO. No phone numbers, Aadhaar or KYC fields.
6. **Test and diagnostic endpoints** (`notifications/create-test`, `push/test`, `push/test-chat`, Swagger UI) should be off or restricted in production. `create-test` changes data via GET.
7. **Ownership checks (IDOR).** Contractor endpoints with `{assignmentId}` must confirm the assignment belongs to the caller. Admin endpoints with `{id}` must confirm the record is inside the admin's assigned districts.
8. **Profile update** (`POST /api/settings/profile`) should require the current password for password changes and ignore any role or district fields in the body.

## Files

| File | Purpose |
|---|---|
| `README.md` | This document |
| `AXO-G_API_Catalog.xlsx` | Filterable catalog (All APIs), counts by module/method/access (Summary) and Review Notes |
# AXO-G CRM

AXO-G House Maker CRM System is a comprehensive Customer Relationship Management application built with Spring Boot. It features an API for client/contractor interactions and an Admin Panel built with JSP. The system includes lead management, contractor registration, intelligent lead assignment, and Firebase push notifications.

## 🚀 Features

* **Admin Dashboard:** Secure JSP-based admin panel for managing leads and contractors.
* **Lead Management:** Create, assign, and track leads.
* **Smart Matching Engine:** Intelligent lead assignment to contractors based on specific criteria.
* **Contractor Management:** Contractor registration, approval/rejection workflows, and notes.
* **Push Notifications:** Integrated Firebase Cloud Messaging (FCM) for real-time alerts.
* **Security:** JWT-based authentication for APIs and Spring Security for the Admin Panel.
* **Caching:** Redis integration for performance optimization.
* **API Documentation:** Swagger UI integration for easy API testing and exploration.

## 🛠️ Technology Stack

* **Backend Framework:** Spring Boot 2.7.18 (Java 8)
* **Database:** MySQL
* **ORM:** Spring Data JPA / Hibernate
* **View Layer (Admin):** JSP (JavaServer Pages) with JSTL
* **Security:** Spring Security, JWT (JSON Web Tokens)
* **Caching:** Redis
* **Notifications:** Firebase Admin SDK (FCM)
* **API Docs:** Springdoc OpenAPI (Swagger UI)
* **Utilities:** Lombok, Apache POI (Excel handling)

## ⚙️ Prerequisites

Before you begin, ensure you have the following installed:

* Java Development Kit (JDK) 8
* Apache Maven (or use the included Maven Wrapper `mvnw`)
* MySQL Server
* Redis Server
* Firebase Admin SDK credentials (JSON file)

## 🚦 Getting Started

### 1. Database Setup

1. Create a MySQL database (configured as per your `application.properties`).
2. Update the `src/main/resources/application.properties` with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/your_database_name
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### 2. Redis Setup

Ensure your local Redis server is running on the default port (6379), or update the properties if it's hosted elsewhere.

### 3. Firebase Setup

Place your Firebase service account JSON key in the appropriate directory and ensure the path is correctly configured in your `application.properties`.

### 4. Build & Run

You can run the application directly using the Maven wrapper:

```bash
# Clean and install dependencies
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

Alternatively, you can build the WAR file and deploy it to a standalone Tomcat server.

## 📖 API Documentation

Once the application is running, you can access the Swagger UI to view and test the API endpoints:

* **Swagger UI:** `http://localhost:8080/swagger-ui.html` (Port may vary based on your configuration)

## 📁 Project Structure

* `src/main/java/com/axog/crm`: Contains all the Java source code (Controllers, Services, Repositories, Entities, etc.).
* `src/main/resources`: Contains configuration files (`application.properties`) and static assets.
* `src/main/webapp/WEB-INF/views`: Contains JSP files for the Admin Panel.

# 🚀 AXO-G CRM System

A full-featured **Customer Relationship Management (CRM)** system designed to manage leads, contractors, employees, and real-time business workflows.

---

## 📌 Project Overview

AXO-G CRM is a centralized platform that helps businesses:

- 📋 Manage customer leads efficiently  
- 👷 Assign and track contractors  
- 👥 Manage employees across districts  
- ⚡ Track urgent & unassigned leads  
- 🔐 Secure access with authentication & roles  

---

## 🏗️ Tech Stack

### Backend
- Java 8
- Spring Boot
- Spring Security (JWT)
- Hibernate / JPA
- MySQL

### Frontend
- JSP (Java Server Pages)
- HTML / CSS / JavaScript

### Tools
- Maven
- Git & GitHub
- VS Code / IntelliJ

---

## ✨ Features

### 📊 Dashboard
- Total leads overview  
- Today’s leads tracking  
- Active contractors  
- Employee insights  

### 📋 Lead Management
- Create, update, delete leads  
- Filter by status (URGENT, UNASSIGNED, etc.)  
- Assign leads to contractors  

### 👷 Contractor Management
- Contractor listing & ranking  
- Subscription-based access  

### 👥 Employee Management
- Manage employees by district/state  
- Role-based access  

### 🔐 Security
- JWT-based authentication  
- Role-based authorization (Admin / Super Admin)

---

## 📂 Project Structure
axo-g-crm/
│── src/
│── controller/
│── service/
│── repository/
│── entity/
│── dto/
│── security/
│── resources/
│── views/ (JSP)
│── pom.xml

###Key Learnings
Built scalable backend using Spring Boot
Implemented role-based authentication
Designed modular JSP layout system
Integrated REST APIs with frontend
Managed real-world business workflows

###🚀 Future Enhancements
📊 Charts & analytics dashboard
🔔 Notifications system
📱 Mobile app integration
🌐 API optimization & caching

