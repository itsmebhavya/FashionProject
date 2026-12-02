🛍️ FashionProject – Full-Stack E-Commerce Web Application

A full-stack fashion e-commerce web application developed using **Java, JSP, Servlets, JDBC, and MySQL**, following the **MVC architecture**.

The application provides an online shopping experience where customers can browse products, manage shopping carts and wishlists, place and cancel orders, track delivery status, and submit product reviews and ratings. It also includes a dedicated admin dashboard for managing products, customers, registered users, and orders.

The project is hosted in a **GitHub repository** and runs locally using **Apache Tomcat**. It is not currently deployed on a public hosting platform.

---

🆕 Recently Updated

- **Customer Order Cancellation & Stock Restoration:** Customers can cancel eligible orders directly from **My Order History**, automatically restoring product stock and updating order status.
- **Customer Reviews & Ratings:** Customers can rate products (1 to 5 stars), submit written reviews on product detail pages, and view average ratings and customer feedback.
- **Product Catalog Filtering & Wishlist:** Enhanced browsing with search keywords, category filters, price range filters, sorting, and wishlist actions (`Move to Cart` and `Remove`).

---

📸 Project Screenshots

 🛍️ Customer Interface

| Login Page | Home Page | Product Catalog |
|:---:|:---:|:---:|
| ![Login](./login-page.png) | ![Home](./home-hero.png) | ![Catalog](./product-catalog.png) |

| Categories | Product Details | Shopping Bag |
|:---:|:---:|:---:|
| ![Categories](./shop-by-categories.png) | ![Product Details](./product-details.png) | ![Shopping Bag](./shopping-bag.png) |

| Customer Reviews & Ratings |
|:---:|
| ![Customer Reviews](./product-reviews.png) |

📦 Orders and Notifications

| Order Confirmation | My Order History | Email Notification |
|:---:|:---:|:---:|
| ![Confirmation](./order-confirmation.png) | ![My Order History](./my-orders.png) | ![Email](./email-notification.png) |

🛡️ Admin Dashboard

![Admin Dashboard](./admin-dashboard.png)

---

✨ Key Features

🛍️ Customer Side

- **Registration and Login:** Session-based authentication for registered customers.
- **Product Catalog:** Browse products with search, category filters, price range filters, and sorting.
- **Shopping Cart & Wishlist:** Add or remove products, select sizes, update quantities, calculate subtotals, and move wishlist items to the cart.
- **Checkout:** Place orders with available payment options, including Cash on Delivery (COD) and online payment selection.
- **Order Confirmation:** Display order details and confirmation after successful checkout.
- **Order History & Cancellation:** View previous orders, track delivery status, and cancel eligible orders with stock restoration.
- **Customer Reviews & Ratings:** Submit star ratings and written reviews on product detail pages.
- **Email Notifications:** Send order confirmation emails using the JavaMail API.
- **SMS Notifications:** Send order updates and delivery notifications using Twilio SMS.

🛡️ Admin Side

- **Admin Dashboard:** Display total revenue, total orders, active products, and pending orders.
- **Product Management:** Add, view, edit, and delete products and manage stock.
- **Customer Management:** View and manage customer information.
- **Order Management:** View customer orders and update delivery statuses.
- **User Management:** View registered users.
- **Role-Based Access Control:** Maintain separate ADMIN and CUSTOMER roles with restricted admin access.

---

🏗️ System Architecture – MVC

This project follows the **Model-View-Controller (MVC)** architecture to separate application logic, presentation, and request handling.

| Layer | Responsibility | Technologies |
|:---|:---|:---|
| Model | Represents application data and business logic | Java |
| View | Displays the user interface | JSP, HTML5, CSS3, JavaScript |
| Controller | Handles HTTP requests and application flow | Java Servlets |
| Data Access | Performs database operations | JDBC, DAO |
| Database | Stores application data | MySQL |

 Request Flow

```text
        User / Browser
               |
               v
        HTTP Request
               |
               v
      Servlet (Controller)
               |
               v
       Model / DAO Classes
               |
               v
        JDBC Connection
               |
               v
        MySQL Database
               |
               v
       Servlet Processes Data
               |
               v
          JSP (View)
               |
               v
       Response to Browser
