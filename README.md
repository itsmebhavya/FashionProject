# 🛍️ FashionProject — Full-Stack E-Commerce Web Application

A full-stack fashion e-commerce web application built with **Java Servlets, JSP, JDBC and MySQL**, following the **MVC architecture** and deployed on **Apache Tomcat**. Customers can browse and buy products, and admins can manage the catalog and orders from a dedicated dashboard.

**🎥 Demo Video:** [Watch here](ADD_YOUR_YOUTUBE_OR_DRIVE_LINK)

---

## 📸 Screenshots

| Login | Home | Product Catalog |
| :---: | :---: | :---: |
| ![Login](screenshots/01-login-page.png) | ![Home](screenshots/02-home-hero.png) | ![Catalog](screenshots/03-product-catalog.png) |

| Categories | Product Details | Shopping Bag |
| :---: | :---: | :---: |
| ![Categories](screenshots/09-shop-by-categories.png) | ![Details](screenshots/10-product-details.png) | ![Bag](screenshots/05-shopping-bag.png) |

| Order Confirmation | Order History | Email Notification |
| :---: | :---: | :---: |
| ![Confirmation](screenshots/06-order-confirmation.png) | ![History](screenshots/04-order-history.png) | ![Email](screenshots/07-email-notification.png) |

| Admin Dashboard |
| :---: |
| ![Admin](screenshots/08-admin-dashboard.png) |

---

## ✨ Key Features

### 🛍️ Customer Side
- **Registration and Login:** Session-based authentication for registered users.
- **Product Catalog:** Browse products with search, category filters and price range filters.
- **Shopping Cart and Wishlist:** Add or remove items, choose size, change quantity and see live subtotals.
- **Checkout:** Place orders with multiple payment options (COD, UPI, Credit Card).
- **Email Notifications:** Order confirmation email sent through the JavaMail API after checkout.
- **Order History:** View past orders and their status (`PROCESSING`, `SHIPPED`, `DELIVERED`).

### 🛡️ Admin Side
- **Dashboard Statistics:** Total revenue, total orders, active listings and orders waiting to be fulfilled.
- **Product Management:** Add, view, edit and delete products and update stock.
- **Order Management:** View all orders and update their delivery status.
- **Role-Based Access:** Separate `ADMIN` and customer roles, so admin pages are available only to admins.

---

## 🏗️ Architecture (MVC)

| Layer | Responsibility | Implemented with |
| :--- | :--- | :--- |
| **Model** | Data classes and database access | Java classes + DAO classes (JDBC) |
| **View** | User interface | JSP, HTML5, CSS3, JavaScript |
| **Controller** | Handles requests and responses | Java Servlets |

**Request flow:** Browser → Servlet (Controller) → DAO (JDBC) → MySQL → Servlet → JSP (View) → Browser

---

## 🛠️ Tech Stack

| Layer | Technologies / Tools |
| :--- | :--- |
| **Backend** | Java, Servlets, JSP, JDBC, JavaMail API |
| **Frontend** | HTML5, CSS3, JavaScript |
| **Database** | MySQL, MySQL Workbench |
| **Server and Build** | Apache Tomcat, Apache Maven |
| **IDE and Tools** | Eclipse IDE, Git, GitHub |

---

## 📁 Project Structure

```text
FashionProject/
├── src/
│   └── main/
│       ├── java/            # Servlets (controllers), models, DAO classes, utilities
│       └── webapp/          # JSP pages, CSS, JavaScript and images
├── database/
│   └── schema.sql           # Database tables and sample data
├── screenshots/             # Images used in this README
├── pom.xml                  # Maven dependencies and build configuration
└── README.md
```

---

## 🚀 How to Run This Project

### Prerequisites
- JDK 11 or higher
- Apache Tomcat 9
- MySQL Server and MySQL Workbench
- Eclipse IDE for Enterprise Java Developers (or any IDE with Maven and Tomcat support)

### Steps
1. **Clone the repository**
   ```bash
   git clone https://github.com/itsmebhavya/FashionProject.git
   ```
2. **Create the database**
   - Open MySQL Workbench and run `database/schema.sql`.
3. **Configure the database connection**
   - Open the DB connection class and set your MySQL URL, username and password.
4. **Configure email**
   - Add your sender email and an *app password* for JavaMail in the email utility class.
   - Never commit real passwords to GitHub.
5. **Import into Eclipse**
   - `File → Import → Existing Maven Projects` and select the project folder.
6. **Run on Tomcat**
   - Right-click the project → `Run As → Run on Server` and choose Apache Tomcat.
7. **Open in the browser**
   ```text
   http://localhost:8080/FashionProject/login
   ```

---

## 🔮 Future Improvements
- Hash passwords with BCrypt
- Online payment gateway integration
- Product reviews and ratings
- Pagination for the product catalog
- Forgot-password flow

---

## 👩‍💻 Author

**Bhavya Swami**
- GitHub: [itsmebhavya](https://github.com/itsmebhavya)
  
