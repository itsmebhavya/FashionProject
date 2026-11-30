package com.fashionproject.controller;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashionproject.dao.OrderDAO;
import com.fashionproject.dao.impl.OrderDAOImpl;
import com.fashionproject.model.Order;
import com.fashionproject.model.User;

@WebServlet({"/admin/orders", "/admin/order-details"})
public class AdminOrdersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private User getAuthorizedAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User adminUser = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (adminUser == null || !"ADMIN".equalsIgnoreCase(adminUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }
        return adminUser;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (getAuthorizedAdmin(request, response) == null) {
            return;
        }

        String path = request.getServletPath();
        OrderDAO orderDAO = new OrderDAOImpl();

        if ("/admin/order-details".equals(path)) {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            }

            try {
                int orderId = Integer.parseInt(idParam.trim());
                Order order = orderDAO.getOrderById(orderId);

                if (order == null) {
                    request.getSession().setAttribute("errorMessage", "Order #ORD-" + orderId + " was not found.");
                    response.sendRedirect(request.getContextPath() + "/admin/orders");
                    return;
                }

                request.setAttribute("order", order);
                request.getRequestDispatcher("/WEB-INF/views/admin/admin-order-details.jsp").forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("errorMessage", "Error loading order details: " + e.getMessage());
                request.getRequestDispatcher("/WEB-INF/views/admin/admin-order-details.jsp").forward(request, response);
                return;
            }
        }

        try {
            List<Order> orderList = orderDAO.getAllOrders();
            request.setAttribute("orderList", orderList);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error loading orders: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/admin-orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (getAuthorizedAdmin(request, response) == null) {
            return;
        }

        String action = request.getParameter("action");
        if ("updateStatus".equals(action)) {
            String orderIdParam = request.getParameter("orderId");
            String status = request.getParameter("status");

            if (orderIdParam == null || orderIdParam.trim().isEmpty()) {
                request.getSession().setAttribute("errorMessage", "Order ID is missing.");
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            }

            try {
                int orderId = Integer.parseInt(orderIdParam.trim());
                if (status != null && !status.trim().isEmpty()) {
                    OrderDAO orderDAO = new OrderDAOImpl();
                    boolean updated = orderDAO.updateOrderStatus(orderId, status.trim());
                    if (updated) {
                        request.getSession().setAttribute("successMessage", "Order #ORD-" + orderId + " status updated to " + status.trim() + ".");
                    } else {
                        request.getSession().setAttribute("errorMessage", "Could not update status for Order #ORD-" + orderId + ".");
                    }
                } else {
                    request.getSession().setAttribute("errorMessage", "Status cannot be empty.");
                }
                response.sendRedirect(request.getContextPath() + "/admin/order-details?id=" + orderId);
                return;
            } catch (NumberFormatException e) {
                request.getSession().setAttribute("errorMessage", "Invalid order ID.");
            } catch (Exception e) {
                e.printStackTrace();
                request.getSession().setAttribute("errorMessage", "Error updating order status: " + e.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/orders");
    }
}