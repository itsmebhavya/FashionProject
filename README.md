
# 🛍️ FashionProject – Full-Stack E-Commerce Web Application

A full-stack fashion e-commerce web application developed using **Java, JSP, Servlets, JDBC, and MySQL**, following the **MVC architecture** and deployed on **Apache Tomcat**.

The application provides a complete online shopping experience where customers can browse products, manage shopping carts, place orders, and track deliveries. It also includes a dedicated admin dashboard to manage products, customers, registered users, and orders.

---

## 📸 Project Screenshots

### 🛍️ Customer Interface

| Login Page | Home Page | Product Catalog |
|:---:|:---:|:---:|
| ![Login](./01-login-page.png) | ![Home](./02-home-hero.png) | ![Catalog](./03-product-catalog.png) |

| Categories | Product Details | Shopping Bag |
|:---:|:---:|:---:|
| ![Categories](./09-shop-by-categories.png) | ![Product Details](./10-product-details.png) | ![Shopping Bag](./05-shopping-bag.png) |

### 📦 Orders and Notifications

| Order Confirmation | Order History | Email Notification |
|:---:|:---:|:---:|
| ![Confirmation](./06-order-confirmation.png) | ![Order History](./04-order-history.png) | ![Email](./07-email-notification.png) |

### 🛡️ Admin Dashboard

![Admin Dashboard](./08-admin-dashboard.png)

---

## ✨ Key Features

### 🛍️ Customer Side

- **Registration and Login:** Session-based authentication for registered customers.
- **Product Catalog:** Browse products with search, category filters, and price range filters.
- **Shopping Cart:** Add or remove products, select sizes, update quantities, and calculate subtotals.
- **Checkout:** Place orders with available payment options, including Cash on Delivery (COD) and online payment selections.
- **Order Confirmation:** Display order details and confirmation after successful checkout.
- **Order History:** View previous orders and track delivery status.
- **Email Notifications:** Send order confirmation emails using the JavaMail API.
- **SMS Notifications:** Send order updates and delivery notifications using Twilio SMS.

### 🛡️ Admin Side

- **Admin Dashboard:** Display total revenue, total orders, active products, and pending orders.
- **Product Management:** Add, view, edit, and delete products and manage stock.
- **Customer Management:** View and manage customer information.
- **Order Management:** View customer orders and update delivery statuses.
- **User Management:** View registered users.
- **Role-Based Access Control:** Maintain separate ADMIN and CUSTOMER roles with restricted admin access.

---

## 🏗️ System Architecture – MVC

This project follows the Model-View-Controller (MVC) architecture to separate application logic, presentation, and request handling.

| Layer | Responsibility | Technologies |
|:---|:---|:---|
| Model | Handles application data and database operations | Java, JDBC, DAO |
| View | Displays the user interface | JSP, HTML5, CSS3, JavaScript |
| Controller | Handles HTTP requests and application flow | Java Servlets |

### Request Flow

```text
        User / Browser
               |
               v
          JSP (View)
               |
               v
     Servlet (Controller)
               |
               v
          DAO Classes
               |
               v
       JDBC Connection
               |
               v
        MySQL Database
               |
               v
       Response to Browser
```

---

## 🛠️ Technology Stack

| Category | Technologies |
|:---|:---|
| Programming Language | Java |
| Backend | Java Servlets, JSP, JDBC |
| Frontend | HTML5, CSS3, JavaScript |
| Database | MySQL, MySQL Workbench |
| Architecture | MVC, DAO |
| Email Integration | JavaMail API |
| SMS Integration | Twilio |
| Server | Apache Tomcat |
| Build Tool | Apache Maven |
| IDE | Eclipse IDE |
| Version Control | Git, GitHub |

---

## 📁 Project Structure

```text
FashionProject/
│
├── .settings/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/fashionproject/
│       │       ├── controller/
│       │       ├── model/
│       │       ├── dao/
│       │       └── util/
│       │
│       └── webapp/
│           ├── WEB-INF/
│           ├── css/
│           ├── js/
│           ├── images/
│           └── JSP Pages
│
├── target/
│
├── 01-login-page.png
├── 02-home-hero.png
├── 03-product-catalog.png
├── 04-order-history.png
├── 05-shopping-bag.png
├── 06-order-confirmation.png
├── 07-email-notification.png
├── 08-admin-dashboard.png
├── 09-shop-by-categories.png
├── 10-product-details.png
│
├── .classpath
├── .project
├── pom.xml
└── README.md
```

---

## 🚀 How to Run This Project

### Prerequisites

- JDK 11 or higher
- Apache Tomcat 9
- MySQL Server
- MySQL Workbench
- Eclipse IDE for Enterprise Java Developers
- Git

### Installation Steps

**1. Clone the Repository**

```bash
git clone https://github.com/itsmebhavya/FashionProject.git
```

**2. Open the Project**

- Open Eclipse IDE.
- Select `File → Import → Existing Maven Projects`.
- Browse and select the cloned FashionProject folder.
- Finish importing the project.

**3. Configure MySQL Database**

- Start MySQL Server.
- Open MySQL Workbench.
- Create the required database.
- Execute your project's database SQL script, if provided.

**4. Configure Database Connection**

Update your JDBC connection utility with:

- Database URL
- MySQL username
- MySQL password

**5. Configure Email and SMS Services**

- Configure JavaMail API credentials for email notifications.
- Configure Twilio Account SID, Auth Token, and registered phone number for SMS notifications.
- Keep all passwords, tokens, and API credentials private.

**6. Run the Application**

- Configure Apache Tomcat 9 in Eclipse.
- Right-click the project.
- Select `Run As → Run on Server`.
- Choose Apache Tomcat 9.

**7. Open the Application**

```text
http://localhost:8080/FashionProject/
```

---

## 🔮 Future Enhancements

- Implement BCrypt password hashing.
- Integrate a secure online payment gateway.
- Add product reviews and ratings.
- Implement pagination for the product catalog.
- Improve application security and performance.
- Enhance the shopping experience with additional features.

---

## 👩‍💻 Author

**Bhavya Swami**

- GitHub: [itsmebhavya](https://github.com/itsmebhavya)
- LinkedIn: [Bhavya Swami](https://www.linkedin.com/in/bhavyaswami/)

---

⭐ If you find this project interesting, feel free to explore the repository!

