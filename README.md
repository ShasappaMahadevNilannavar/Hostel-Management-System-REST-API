# Hostel Management System – Full Stack Web Application

A modern, responsive **Hostel Management System** built with **Spring Boot**, **Spring Data JPA**, **MySQL**, **Bootstrap 5**, **Chart.js**, and **Vanilla JavaScript (Fetch API)**.

---

## 1. Project Overview & Objectives
The Hostel Management System streamlines daily hostel administration by managing student registrations, room allocations with bed capacity enforcement, fee collections with transaction history, and real-time analytical reports.

### Objectives
- Automate pending fee calculations (`PendingFees = TotalFees - FeesPaid`).
- Enforce room capacity limits using live student occupancy counts.
- Track genuine fee payment transactions via a dedicated `FeePayment` entity.
- Provide actionable reports with Print and CSV Export support.

---

## 2. Features
- **Admin Dashboard**: 8 live KPI cards (Students, Rooms, Occupied/Available Rooms, Total/Collected/Pending Fees, Pending Students), 3 dynamic Chart.js charts, Recent Admissions, Recent Fee Activity, and Pending Fee Alerts.
- **Student Management**: Add, View Profile (+ payment history), Edit, Delete, Search by Name/ID, Filter by Room or Fee Status, Sortable columns, and Pagination.
- **Room Management**: Add, Edit, Delete rooms, prevent duplicate room numbers, track live occupied/available beds, and view room occupants.
- **Fee Management**: Student-wise fee status (`PAID`, `PARTIALLY PAID`, `PENDING`), Record Payment modal, and complete Payment Transaction History.
- **Reports & Analytics**: Pending Fees, Room Occupants, Admission Date Range, All Students, Fully Paid Students, and Room Occupancy reports with **Print** and **Export to CSV**.
- **UI/UX**: Navy blue & cyan theme, Light/Dark mode switch, responsive mobile sidebar, and Bootstrap toast notifications.

---

## 3. Technology Stack
- **Backend**: Java 17, Spring Boot 3.2.5, Spring Web, Spring Data JPA (Hibernate), Spring Validation, Maven
- **Database**: MySQL 8+ (`hostel_db`)
- **Frontend**: HTML5, CSS3, Bootstrap 5, Bootstrap Icons, Chart.js, Vanilla JavaScript (Fetch API)

---

## 4. Architecture Diagram

```text
[ Browser (Bootstrap 5 + Vanilla JS Fetch API) ]
                     │  HTTP / JSON
                     ▼
[ Controller Layer: HostelController, RoomController, FeePaymentController ]
                     │
                     ▼
[ Service Layer: HostelService, RoomService, FeePaymentService ]
  (Validations, Fee Calculation, Room Capacity Checks)
                     │
                     ▼
[ Repository Layer: Spring Data JPA (JpaRepository) ]
                     │
                     ▼
[ MySQL Database: hostel_db (hostel_students, rooms, fee_payments) ]
```

---

## 5. Database Schema (`hostel_db`)
- **`hostel_students`**: `student_id` (PK), `student_name`, `room_number`, `admission_date`, `total_fees`, `fees_paid`, `pending_fees`
- **`rooms`**: `room_id` (PK), `room_number` (Unique), `room_type`, `room_capacity`, `floor`, `description`
- **`fee_payments`**: `payment_id` (PK), `student_id` (FK → `hostel_students.student_id`), `amount_paid`, `payment_date`, `payment_method`, `remarks`

---

## 6. Project Folder Structure

```text
hostel-management-system/
├── pom.xml
├── database.sql
├── README.md
└── src/
    ├── main/
    │   ├── java/com/hostel/management/
    │   │   ├── HostelManagementApplication.java
    │   │   ├── controller/
    │   │   │   ├── HostelController.java
    │   │   │   ├── RoomController.java
    │   │   │   └── FeePaymentController.java
    │   │   ├── dto/
    │   │   │   ├── HostelStudentDTO.java
    │   │   │   ├── RoomDTO.java
    │   │   │   └── FeePaymentDTO.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── model/
    │   │   │   ├── HostelStudent.java
    │   │   │   ├── Room.java
    │   │   │   └── FeePayment.java
    │   │   ├── repository/
    │   │   │   ├── HostelRepository.java
    │   │   │   ├── RoomRepository.java
    │   │   │   └── FeePaymentRepository.java
    │   │   └── service/
    │   │       ├── HostelService.java
    │   │       ├── RoomService.java
    │   │       └── FeePaymentService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/style.css
    │           └── js/app.js
    └── test/
        └── java/com/hostel/management/service/
            ├── HostelServiceTest.java
            └── RoomAndFeeServiceTest.java
```

---

## 7. API Documentation

### Students (`/api/v1/hostel-students`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/hostel-students` | Get all students |
| `GET` | `/api/v1/hostel-students/{id}` | Get student by ID |
| `POST` | `/api/v1/hostel-students` | Add a new student |
| `PUT` | `/api/v1/hostel-students/{id}` | Update student details |
| `DELETE` | `/api/v1/hostel-students/{id}` | Delete student |
| `GET` | `/api/v1/hostel-students/reports/pending-fees` | Pending fees report (`pendingFees > 0`) |
| `GET` | `/api/v1/hostel-students/reports/paid` | Fully paid students report |
| `GET` | `/api/v1/hostel-students/reports/room?roomNo=A-101` | Room occupants report |
| `GET` | `/api/v1/hostel-students/reports/admissions?start=2026-01-01&end=2026-12-31` | Admission date range report |

### Rooms (`/api/v1/rooms`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/rooms` | Get all rooms with live occupancy |
| `GET` | `/api/v1/rooms/{id}` | Get room by ID |
| `POST` | `/api/v1/rooms` | Add a new room |
| `PUT` | `/api/v1/rooms/{id}` | Update room |
| `DELETE` | `/api/v1/rooms/{id}` | Delete empty room |
| `GET` | `/api/v1/rooms/{id}/occupants` | List students in room |

### Fee Payments (`/api/v1/fee-payments`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/fee-payments` | List all payment transactions |
| `GET` | `/api/v1/fee-payments/student/{studentId}` | Payment history for a student |
| `POST` | `/api/v1/fee-payments` | Record a new fee payment |

---

## 8. Installation & Setup

### Prerequisites
- Java JDK 17+
- Apache Maven 3.8+
- MySQL Server 8.0+

### MySQL Setup
```sql
CREATE DATABASE IF NOT EXISTS hostel_db;
```
Update `src/main/resources/application.properties` with your MySQL username and password:
```properties
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/hostel_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

### Eclipse IDE Setup
1. Open Eclipse → **File → Import → Maven → Existing Maven Projects**.
2. Browse to `hostel-management-system` and click **Finish**.
3. Right-click the project → **Maven → Update Project**.
4. Right-click `HostelManagementApplication.java` → **Run As → Java Application**.

### Run via Terminal
```powershell
mvn clean test
mvn spring-boot:run
```
Open **`http://localhost:8081/`** in your browser.

---

## 9. Screenshots
<img width="1902" height="971" alt="image" src="https://github.com/user-attachments/assets/35721d92-c1d9-4253-8c8f-0412168f8fb3" />
<img width="1915" height="970" alt="image" src="https://github.com/user-attachments/assets/77c85d05-4c6d-4135-9091-dccfabeb27cf" />
<img width="1902" height="1018" alt="image" src="https://github.com/user-attachments/assets/fa958b92-1c47-4d2c-9cae-6e11cf71a6f2" />
<img width="1913" height="1030" alt="image" src="https://github.com/user-attachments/assets/07534cfb-782b-4ab6-9ec8-76e6e751cb39" />
<img width="1917" height="1033" alt="image" src="https://github.com/user-attachments/assets/6e16ea90-3179-464d-8997-4c47a00c935e" />

---
## 10.Deployment URL
https://hostel-management-system-rest-api-production-20f0e18a.up.railway.app/
---
## 11. Future Enhancements
- Role-based authentication (Admin / Warden / Student) with Spring Security.
- Automated PDF fee receipt generation.
- Hostel mess / meal plan billing integration.
