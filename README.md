# ✈ Travel & Tourism Management System
> **College PBL Project Combining Database Management Systems (DBMS) and Object-Oriented Programming (OOP) in Java**

---

## 📌 1. Project Overview

The **Travel & Tourism Management System** is a complete, modular, enterprise-grade desktop application developed in **Java 17+** using **Java Swing** for the graphical frontend and **MySQL 8.0+** accessed via **JDBC** with parameterized `PreparedStatement` queries.

The project is designed specifically to fulfill college PBL (Project-Based Learning) requirements for two core computer science subjects:
1. **Object-Oriented Programming (OOP) in Java** (Encapsulation, Inheritance, Abstraction, Polymorphism, Interfaces, DAO Pattern, Singleton Pattern, Service Layer, Custom Checked/Unchecked Exceptions).
2. **Database Management Systems (DBMS)** (Relational Database Design normalized to 3NF, Primary & Foreign Keys, Cascading Integrity, Indexed queries, SHA-256 + Salted password hashing).

---

## 🛠 2. Tech Stack

| Component | Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java | 17+ | Core programming language |
| **Frontend UI** | Java Swing | JDK Built-in | Desktop GUI (JFrame, CardLayout, JTable, etc.) |
| **Look & Feel** | FlatLaf | 3.4 (with System L&F fallback) | Modern, clean UI theme |
| **Backend DB** | MySQL Server | 8.0+ | Relational persistence |
| **Connectivity** | JDBC (mysql-connector-j) | 9.1.0 | Database driver using `PreparedStatement` |
| **Build Tool** | Apache Maven / Batch Scripts | 3.9+ | Build and dependency lifecycle |

---

## 🏛 3. Package Structure

```
com.travel.tourism
  │
  ├── model/               # Domain Models (OOP Foundation)
  │    ├── Person.java             (Abstract Base - Abstraction & Inheritance)
  │    ├── Customer.java           (Inheritance from Person, Encapsulation)
  │    ├── Bookable.java           (Interface)
  │    ├── PriceCalculable.java    (Interface)
  │    ├── TravelPackage.java      (Abstract Class implementing Bookable, PriceCalculable)
  │    ├── DomesticPackage.java    (Polymorphic subclass with 2% domestic promotion)
  │    ├── InternationalPackage.java (Polymorphic subclass with visa/currency details)
  │    ├── Booking.java            (Reservation model, Encapsulation)
  │    ├── Payable.java            (Interface for payment gateways)
  │    ├── Payment.java            (Abstract Base implementing Payable)
  │    ├── UpiPayment.java         (Polymorphic UPI gateway simulation)
  │    ├── CardPayment.java        (Polymorphic Card payment with Luhn validation)
  │    ├── NetBankingPayment.java  (Polymorphic Net Banking simulator)
  │    ├── Destination.java        (Destination entity)
  │    └── Hotel.java              (Hotel entity with star ratings)
  │
  ├── dao/                 # Data Access Object Pattern (JDBC & SQL separation)
  │    ├── UserDAO.java            (Customer CRUD, email existence, password updates)
  │    ├── PackageDAO.java         (Multi-table JOINs, dynamic search filters)
  │    ├── BookingDAO.java         (Booking creation, status updates, history queries)
  │    └── PaymentDAO.java         (Payment persistence, polymorphic mapping)
  │
  ├── service/             # Business Logic Layer
  │    ├── AuthService.java        (User registration, authentication, profile updates)
  │    ├── BookingService.java     (Booking validation, payment processing, cancellation)
  │    └── PricingCalculator.java  (Group sizing, room allocation, discounts, GST tax)
  │
  ├── exception/           # Custom Exception Hierarchy
  │    ├── InvalidLoginException.java   (Checked - authentication failures)
  │    ├── PaymentFailedException.java  (Checked - payment validation & processing)
  │    ├── InvalidInputException.java   (Checked - form input & validation errors)
  │    └── DatabaseException.java       (Unchecked - runtime SQL wrappers)
  │
  ├── util/                # Cross-Cutting Utilities & Configuration
  │    ├── DBConfig.java           (Centralized connection parameters with env fallback)
  │    ├── DBConnection.java       (Thread-safe Singleton JDBC Connection pool)
  │    ├── PasswordUtil.java       (SHA-256 + 16-byte random salt hashing)
  │    ├── Validator.java          (Email regex, Luhn algorithm, UPI format, phone)
  │    └── UIHelper.java           (Central theme: Deep blue, teal, custom buttons/tables)
  │
  ├── ui/                  # Java Swing Views (CardLayout navigation)
  │    ├── LoginFrame.java         (Split-screen login with validation)
  │    ├── RegisterFrame.java      (Customer onboarding form)
  │    ├── DashboardFrame.java     (Main frame with sidebar navigation & CardLayout)
  │    ├── PersonalDetailsPanel.java (Read-only customer profile summary)
  │    ├── UpdateDetailsPanel.java (Profile update & password change form)
  │    ├── CheckPackagesPanel.java (Interactive package search & card grid)
  │    ├── PackageDetailDialog.java(Modal day-wise itinerary & fare breakdown)
  │    ├── BookPackagePanel.java   (Reservation builder with live price breakdown)
  │    ├── MyBookingsPanel.java    (Customer reservation table with cancel & pay)
  │    ├── PaymentsPanel.java      (Billing board: pending payments & receipt log)
  │    ├── PaymentDialog.java      (Tabbed payment gateway: UPI, Card, Net Banking)
  │    ├── ReceiptDialog.java      (Formatted printable payment receipt)
  │    └── AboutPanel.java         (Project documentation, OOP summary & contact)
  │
  └── TravelApp.java       # Main Desktop Entry Point (FlatLaf setup & EDT launch)
```

---

## 💡 4. OOP Concepts Demonstrated (Viva / Project Evaluation Reference)

| OOP Concept | Where It Is Used | File / Class | Description |
| :--- | :--- | :--- | :--- |
| **Encapsulation** | All Domain Models | `Customer.java`, `Booking.java`, `TravelPackage.java`, `Payment.java` | All data fields are declared `private`. Access is strictly mediated via getter and setter methods with input guards. |
| **Inheritance** | User Hierarchy | `Person.java` ➔ `Customer.java` | `Customer` inherits common identity attributes (`id`, `name`, `email`, `phone`) from the abstract base class `Person`. |
| **Inheritance** | Package Hierarchy | `TravelPackage.java` ➔ `DomesticPackage.java`, `InternationalPackage.java` | Subclasses inherit itinerary, pricing, and hotel associations while specializing for domestic vs foreign travel. |
| **Inheritance** | Payment Hierarchy | `Payment.java` ➔ `UpiPayment.java`, `CardPayment.java`, `NetBankingPayment.java` | Concrete payment types inherit common billing attributes (`bookingId`, `amount`, `transactionId`, `status`). |
| **Abstraction** | Abstract Classes | `Person.java`, `TravelPackage.java`, `Payment.java` | Cannot be directly instantiated. Declare abstract contracts (`getRole()`, `getPackageCategory()`, `validate()`, `processPayment()`). |
| **Polymorphism** | Payment Processing | `Payment` subclasses in `PaymentDialog.java` & `BookingService.java` | The UI instantiates whichever payment subclass the user selected. The service calls `payment.validate()` and `payment.processPayment()` uniformly without branching on types. |
| **Polymorphism** | Package Discounts | `DomesticPackage.calculateDiscount(int)` | Overrides base group discount calculation to grant an additional 2% domestic tourism promotion. |
| **Interfaces** | Multiple Interface Implementation | `Bookable.java`, `PriceCalculable.java`, `Payable.java` | `TravelPackage` implements both `Bookable` (availability, details) and `PriceCalculable` (base price, discounts, GST). `Payment` implements `Payable`. |
| **Custom Exceptions** | Domain-Specific Error Handling | `com.travel.tourism.exception.*` | Custom exception hierarchy distinguishing between `InvalidLoginException`, `PaymentFailedException`, `InvalidInputException`, and unchecked `DatabaseException`. |
| **Design Patterns** | **Singleton Pattern** | `DBConnection.java` | Thread-safe, lazy-initialized single instance maintaining an active JDBC connection. |
| **Design Patterns** | **DAO Pattern** | `UserDAO`, `PackageDAO`, `BookingDAO`, `PaymentDAO` | Complete separation of SQL data access logic from domain models and business services. |
| **Design Patterns** | **Service Layer** | `AuthService`, `BookingService`, `PricingCalculator` | Centralizes business rules (password hashing, pricing formulas, booking workflows) away from UI controllers. |

---

## 🗄 5. Database Schema & 3NF Normalization

The database is normalized to **Third Normal Form (3NF)**:
1. **1NF**: All attributes are atomic (no repeating groups; composite values separated).
2. **2NF**: In 1NF and every non-key attribute is fully functionally dependent on the primary key (no partial dependencies).
3. **3NF**: In 2NF and no transitive functional dependencies exist (e.g., hotel information is separated into `hotels`, destination info into `destinations`).

### Relational Schema Summary:
- **`users`** (`id` PK, `name`, `email` UNIQUE, `password`, `salt`, `phone`, `address`, `city`, `country`, `member_since`)
- **`destinations`** (`id` PK, `country`, `city`, `description`, `image_file_name`)
- **`hotels`** (`id` PK, `name`, `star_rating`, `room_type`, `destination_id` FK ➔ `destinations.id`)
- **`packages`** (`id` PK, `name`, `destination_id` FK ➔ `destinations.id`, `hotel_id` FK ➔ `hotels.id`, `days`, `nights`, `meal_plan`, `transport_type`, `transport_details`, `price_per_person`, `places_covered`, `inclusions`, `exclusions`, `itinerary`, `cancellation_policy`, `package_type`)
- **`bookings`** (`id` PK, `user_id` FK ➔ `users.id`, `package_id` FK ➔ `packages.id`, `travelers`, `travel_date`, `total_price`, `status`, `booking_date`)
- **`payments`** (`id` PK, `booking_id` FK ➔ `bookings.id`, `method`, `amount`, `transaction_id` UNIQUE, `status`, `payment_date`)

---

## 📊 6. Entity-Relationship (ER) Diagram Description

### Mermaid ER Diagram:
```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : places
    DESTINATIONS ||--o{ HOTELS : contains
    DESTINATIONS ||--o{ PACKAGES : features
    HOTELS ||--o{ PACKAGES : provides_stay
    PACKAGES ||--o{ BOOKINGS : reserved_in
    BOOKINGS ||--o{ PAYMENTS : settled_by

    USERS {
        int id PK
        string name
        string email UK
        string password
        string salt
        string phone
        string address
        string city
        string country
        date member_since
    }

    DESTINATIONS {
        int id PK
        string country
        string city
        text description
        string image_file_name
    }

    HOTELS {
        int id PK
        string name
        int star_rating
        string room_type
        int destination_id FK
    }

    PACKAGES {
        int id PK
        string name
        int destination_id FK
        int hotel_id FK
        int days
        int nights
        string meal_plan
        string transport_type
        decimal price_per_person
        enum package_type
    }

    BOOKINGS {
        int id PK
        int user_id FK
        int package_id FK
        int travelers
        date travel_date
        decimal total_price
        enum status
        datetime booking_date
    }

    PAYMENTS {
        int id PK
        int booking_id FK
        enum method
        decimal amount
        string transaction_id UK
        enum status
        datetime payment_date
    }
```

---

## 🚀 7. Step-by-Step Setup & How to Run

### Prerequisites:
1. **JDK 17 or higher** installed and available on your PATH.
2. **MySQL Server 8.0+** running locally on port `3306`.

### Step 1: Create Database & Import Schema
Open MySQL Workbench, MySQL Shell, or command line:
```bash
mysql -u root -p < "c:/Users/CHINTHAMADUKU ADITYA/Desktop/project 1/database/schema.sql"
```
Or inside MySQL Workbench:
1. Open `database/schema.sql`.
2. Click **Execute (Lightning Icon)** to create `travel_tourism` database and seed the 12 packages and demo user.

### Step 2: Configure Database Credentials
Open `src/main/java/com/travel/tourism/util/DBConfig.java`:
```java
// Default credentials (adjust if your MySQL root password is not "root"):
public static final String URL = "jdbc:mysql://localhost:3306/travel_tourism?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
public static final String USER = "root";
public static final String PASSWORD = "your_mysql_password";
```
*(Tip: You can also pass credentials at runtime without changing code: `-Ddb.password=your_password`)*

### Step 3: Run the Application

#### Option A: Quick Windows Launcher (Double-Click)
Simply double click:
```
run.bat
```
*(Or run `.\run.ps1` in PowerShell)*

#### Option B: Using Maven
```bash
mvn clean compile exec:java -Dexec.mainClass="com.travel.tourism.TravelApp"
```

#### Option C: In IntelliJ IDEA / NetBeans / Eclipse
1. Open the project folder (`project 1`).
2. IntelliJ / Eclipse will recognize the `pom.xml` as a standard Maven project.
3. Open `src/main/java/com/travel/tourism/TravelApp.java`.
4. Right-click and choose **Run 'TravelApp.main()'**.

---

## 🔑 8. Demo User Credentials

| Field | Demo Credential |
| :--- | :--- |
| **Email ID** | `demo@travel.com` |
| **Password** | `demo123` |
| **Role** | Customer |
| **Account Name** | Demo User |

*(You can also click **"New user? Register"** on the login screen to register your own account with validation!)*

---

## 🧪 9. Automated Verification Suite

An automated end-to-end verification suite is included in `src/test/java/com/travel/tourism/TestFlow.java`. To run the verification tests:
```bash
java -cp "target/classes;lib/*" com.travel.tourism.TestFlow
```
The suite verifies:
- SHA-256 password hashing with 16-byte random salt.
- Input validation (Email regex, 10-digit phone, UPI VPA format, Luhn Mod-10 card check).
- Inheritance and polymorphism across Domestic & International packages.
- Polymorphic payment processing across UPI, Card, and Net Banking gateways.
- Room allocation and tiered group discounts (5% for 4-6 travelers, 10% for 7+).
- Complete CRUD database transactions when connected to MySQL.

---

## 👨‍💻 Project PBL Submission Checklist

- [x] Java 17+ with Java Swing only (No JavaFX/Web/Electron)
- [x] MySQL accessed exclusively through JDBC `PreparedStatement`
- [x] Full OOP implementation with class headers stating demonstrated concepts
- [x] Encapsulation (private fields, getters/setters)
- [x] Inheritance (`Person` -> `Customer`, `TravelPackage` -> `DomesticPackage`/`InternationalPackage`)
- [x] Abstraction & Polymorphism (`Payment` -> `UpiPayment`, `CardPayment`, `NetBankingPayment`)
- [x] Interfaces (`Bookable`, `PriceCalculable`, `Payable`)
- [x] Custom Exceptions (`InvalidLoginException`, `PaymentFailedException`, `InvalidInputException`, `DatabaseException`)
- [x] DAO Pattern (`UserDAO`, `PackageDAO`, `BookingDAO`, `PaymentDAO`)
- [x] Singleton Pattern (`DBConnection`)
- [x] Service Layer (`AuthService`, `BookingService`, `PricingCalculator`)
- [x] Normalized 3NF Database Schema with 12 Destination Packages
- [x] FlatLaf professional theme with fallback
- [x] Resizable 1280x720 desktop interface with real Swing components
