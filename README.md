# Agro Equipment Rental Management System

## 🌾 Overview
The **Agro Equipment Rental Management System** is a web-based platform that enables farmers to rent agricultural machinery such as tractors, harvesters, and irrigation tools. The system facilitates efficient resource sharing, transparent payments, and effective management of agricultural equipment rentals.

---

## 🎯 Objective
- Provide farmers access to agricultural machinery without owning them.
- Allow equipment owners to earn revenue by renting their machines.
- Ensure transparent transactions and feedback-based service improvement.
- Simplify booking, payment, and feedback processes through a centralized online system.

---

## 🧩 Core Features / Use Cases

1. **User Authentication**  
   - Secure login and registration for farmers and equipment owners.  
   - Role-based access control.

2. **Equipment Listing**  
   - Owners can list machinery with details like name, type, model, rental rate, and availability.  
   - Farmers can browse and filter equipment.

3. **Booking Management**  
   - Farmers can book equipment for desired dates.  
   - The system prevents double-booking and tracks schedules.

4. **Payment Tracking**  
   - Handles secure transactions and receipts.  
   - Owners can track their earnings.

5. **Feedback System**  
   - Collects reviews and ratings after rental completion.  
   - Improves trust and service quality.

---

## ⚙️ System Modules

| Module | Description |
|--------|-------------|
| **User Management** | Handles registration, login, and role-based access. |
| **Equipment Module** | Manages equipment listings, availability, and maintenance. |
| **Booking Module** | Schedules and tracks equipment bookings. |
| **Payment Module** | Processes transactions and generates receipts. |
| **Feedback Module** | Stores user ratings and reviews. |

---

## 💽 Database Design

**Entities and Relationships:**
- **User(UserID, Name, Role, Contact, Password)**
- **Equipment(EquipID, OwnerID, Name, Type, RentRate, Status)**
- **Booking(BookingID, FarmerID, EquipID, StartDate, EndDate, TotalAmount, Status)**
- **Payment(PaymentID, BookingID, Amount, PaymentDate, PaymentStatus)**
- **Feedback(FeedbackID, BookingID, Rating, Comments, Date)**

**Relationships:**
- A **User (Owner)** can have multiple equipment items.  
- A **Farmer** can make multiple bookings.  
- Each **Booking** generates one **Payment** and can have one **Feedback**.

---

## 🌐 RESTful API Endpoints

| Feature | Method | Endpoint | Description |
|---------|--------|---------|-------------|
| Register User | POST | `/api/users/register` | Add a new user |
| Login | POST | `/api/users/login` | Authenticate user |
| List Equipment | GET | `/api/equipment` | Fetch all available equipment |
| Add Equipment | POST | `/api/equipment` | Add new equipment by owner |
| Book Equipment | POST | `/api/bookings` | Create a new booking |
| Payment | POST | `/api/payments` | Process payment for booking |
| Feedback | POST | `/api/feedback` | Add rating and review after booking |

---

## 🔐 Authentication & Validation
- Secure login using JWT or other authentication methods.  
- Validates all user inputs including dates, amounts, and availability.  

---

## ⚠️ Error Handling
- Handles exceptions like:
  - `EquipmentNotAvailableException`  
  - `PaymentFailedException`  
  - `InvalidBookingException`  
- Provides meaningful error messages to users.

---

## 🖥️ UML & Design Diagrams
- **Use Case Diagram** – Interaction between Farmers, Owners, and Admin.  
- **Class Diagram** – Core classes: User, Equipment, Booking, Payment, Feedback.  
- **Sequence Diagram** – Workflow for booking and payment.  
- **ER Diagram** – Database entity relationships.

---

## 🌟 Benefits
- Easy access to machinery without ownership costs.  
- Promotes sharing economy in agriculture.  
- Transparent transactions and accountability.  
- Time and cost savings for both farmers and owners.  
- Digital record-keeping and maintenance tracking.

---


