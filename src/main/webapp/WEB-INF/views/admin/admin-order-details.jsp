<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Order Details - Fashion Project</title>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Inter:wght@400;500;600&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg-sidebar: #f5e6cc;
            --text-sidebar: #3f4254;
            --text-sidebar-hover: #181c32;
            --accent-active: #ffffff;
            --bg-main: #f4f5f7;
            --card-bg: #ffffff;
            --text-main: #3f4254;
            --border-color: #ebedf2;
        }
        *, *::before, *::after {
            box-sizing: border-box;
        }
        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg-main);
            color: var(--text-main);
            margin: 0;
            padding: 0;
            display: flex;
        }
        .admin-sidebar {
            width: 260px;
            height: 100vh;
            background-color: var(--bg-sidebar);
            border-right: 1px solid rgba(0, 0, 0, 0.08);
            position: fixed;
            top: 0;
            left: 0;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            padding: 30px 20px;
        }
        .sidebar-brand {
            font-family: 'Playfair Display', serif;
            font-size: 1.3rem;
            font-weight: 700;
            color: #181c32;
            text-decoration: none;
            margin-bottom: 35px;
            display: block;
        }
        .sidebar-menu { list-style: none; padding: 0; margin: 0; flex-grow: 1; }
        .sidebar-menu li { margin-bottom: 8px; }
        .sidebar-menu a {
            color: var(--text-sidebar);
            text-decoration: none;
            display: block;
            padding: 12px 18px;
            border-radius: 8px;
            font-weight: 500;
            font-size: 0.92rem;
        }
        .sidebar-menu a.active, .sidebar-menu a:hover {
            background-color: var(--accent-active);
            color: #181c32;
            font-weight: 600;
        }
        .sidebar-footer { border-top: 1px solid rgba(0, 0, 0, 0.1); padding-top: 20px; }
        .logout-link { color: var(--text-sidebar); text-decoration: none; font-size: 0.9rem; font-weight: 600; }
        .admin-main { margin-left: 260px; flex-grow: 1; padding: 40px; width: calc(100% - 260px); }
        .card {
            background: var(--card-bg);
            border-radius: 14px;
            padding: 26px 30px;
            border: 1px solid var(--border-color);
            margin-bottom: 24px;
        }
        .topbar { display: flex; justify-content: space-between; align-items: center; }
        .btn-secondary {
            background-color: #f3f6f9;
            color: #3f4254;
            padding: 10px 18px;
            border-radius: 8px;
            text-decoration: none;
            font-size: 0.9rem;
            font-weight: 600;
            border: 1px solid #d8d8d8;
        }
        .btn-primary {
            background-color: #181c32;
            color: #fff;
            padding: 10px 18px;
            border-radius: 8px;
            border: none;
            font-size: 0.9rem;
            font-weight: 600;
            cursor: pointer;
        }
        .grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 24px; }
        select {
            padding: 10px 14px;
            border-radius: 8px;
            border: 1px solid #d8d8d8;
            font-size: 0.92rem;
            margin-right: 10px;
        }
        table { width: 100%; border-collapse: collapse; margin-top: 12px; }
        th, td { padding: 14px 16px; border-bottom: 1px solid var(--border-color); text-align: left; }
        th { background: #f8f9fa; font-size: 0.78rem; text-transform: uppercase; color: #5e6278; }
        .alert-success { background: #e6f4ea; color: #137333; padding: 14px 18px; border-radius: 8px; margin-bottom: 20px; }
        .alert-error { background: #f8d7da; color: #721c24; padding: 14px 18px; border-radius: 8px; margin-bottom: 20px; }
    </style>
</head>
<body>
    <div class="admin-sidebar">
        <div>
            <a href="${pageContext.request.contextPath}/home" class="sidebar-brand">
                <span style="color: #ff6b35;">&#10022;</span> Fashion Project
            </a>
            <ul class="sidebar-menu">
                <li><a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/products">Catalog / Products</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/orders" class="active">Customer Orders</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/users">Registered Users</a></li>
            </ul>
        </div>
        <div class="sidebar-footer">
            <a href="${pageContext.request.contextPath}/logout" class="logout-link">Logout</a>
        </div>
    </div>

    <div class="admin-main">
        <div class="card topbar">
            <div>
                <h2 style="margin: 0 0 6px 0; font-family: 'Playfair Display', serif;">Order #ORD-${order.orderId}</h2>
                <p style="margin: 0; color: #7e8299;">Placed on: ${order.orderDate} &bull; Current Status: <strong>${order.orderStatus}</strong></p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/orders" class="btn-secondary">&larr; Back to Orders</a>
        </div>

        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert-success">${sessionScope.successMessage}</div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="alert-error">${sessionScope.errorMessage}</div>
            <c:remove var="errorMessage" scope="session"/>
        </c:if>

        <div class="grid-2">
            <div class="card">
                <h3 style="margin-top: 0;">Delivery &amp; Payment</h3>
                <p><strong>Customer:</strong> ${order.deliveryName}</p>
                <p><strong>Phone:</strong> ${order.deliveryPhone}</p>
                <p><strong>Address:</strong> ${order.deliveryAddressLine1}<c:if test="${not empty order.deliveryAddressLine2}">, ${order.deliveryAddressLine2}</c:if>, ${order.deliveryCity}, ${order.deliveryState} - ${order.deliveryPincode}, ${order.deliveryCountry}</p>
                <p><strong>Payment Method:</strong> ${order.paymentMethod}</p>
                <p><strong>Total Amount:</strong> &#8377;${order.totalAmount}</p>
            </div>

            <div class="card">
                <h3 style="margin-top: 0;">Update Order Status</h3>
                <form action="${pageContext.request.contextPath}/admin/order-details" method="post">
                    <input type="hidden" name="action" value="updateStatus" />
                    <input type="hidden" name="orderId" value="${order.orderId}" />
                    <label for="status" style="display: block; margin-bottom: 10px; font-weight: 500;">Select New Status:</label>
                    <select id="status" name="status">
                        <option value="PENDING" ${order.orderStatus == 'PENDING' ? 'selected' : ''}>PENDING</option>
                        <option value="Processing" ${order.orderStatus == 'Processing' ? 'selected' : ''}>Processing</option>
                        <option value="Packed" ${order.orderStatus == 'Packed' ? 'selected' : ''}>Packed</option>
                        <option value="Shipped" ${order.orderStatus == 'Shipped' ? 'selected' : ''}>Shipped</option>
                        <option value="DELIVERED" ${order.orderStatus == 'DELIVERED' ? 'selected' : ''}>DELIVERED</option>
                        <option value="CANCELLED" ${order.orderStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                    </select>
                    <button type="submit" class="btn-primary">Save Status</button>
                </form>
            </div>
        </div>

        <div class="card">
            <h3 style="margin-top: 0;">Ordered Items</h3>
            <table>
                <thead>
                    <tr>
                        <th>Product</th>
                        <th>Variant ID</th>
                        <th>Quantity</th>
                        <th>Unit Price</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty order.orderItems}">
                            <c:forEach var="item" items="${order.orderItems}">
                                <tr>
                                    <td>${not empty item.productName ? item.productName : 'Item'}</td>
                                    <td>${item.variantId}</td>
                                    <td>${item.quantity}</td>
                                    <td>&#8377;${item.price}</td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="4" style="text-align: center; color: #7e8299;">No items found for this order.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>