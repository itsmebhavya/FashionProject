package com.fashionproject.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashionproject.dao.CartItemDAO;
import com.fashionproject.dao.OrderDAO;
import com.fashionproject.dao.impl.CartItemDAOImpl;
import com.fashionproject.dao.impl.OrderDAOImpl;
import com.fashionproject.model.CartItem;
import com.fashionproject.model.Order;
import com.fashionproject.model.User;
import com.fashionproject.util.DBConnection;
import com.fashionproject.util.EmailUtil;
import com.fashionproject.util.SmsService;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CartItemDAO cartItemDAO = new CartItemDAOImpl();
    private final OrderDAO orderDAO = new OrderDAOImpl();

    public static class SavedAddress {
        private int addressId;
        private String fullName;
        private String phone;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String pincode;
        private String country;
        private boolean defaultAddress;

        public int getAddressId() { return addressId; }
        public void setAddressId(int addressId) { this.addressId = addressId; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getAddressLine1() { return addressLine1; }
        public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }

        public String getAddressLine2() { return addressLine2; }
        public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public boolean isDefaultAddress() { return defaultAddress; }
        public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User loggedInUser = getLoggedInUser(request);
        if (loggedInUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int cartId = getCartIdForUser(loggedInUser);
        List<CartItem> allCartItems = cartItemDAO.getCartItemsByCartId(cartId);

        if (allCartItems == null || allCartItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        String[] selectedIdsParam = request.getParameterValues("selectedCartItemIds");
        List<CartItem> selectedItems = filterSelectedCartItems(allCartItems, selectedIdsParam);

        if (selectedItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        List<Integer> selectedItemIds = new ArrayList<>();
        for (CartItem item : selectedItems) {
            selectedItemIds.add(item.getCartItemId());
        }

        BigDecimal cartTotal = calculateCartTotal(selectedItems);
        attachCheckoutAttributes(request, loggedInUser, selectedItems, selectedItemIds, cartTotal);

        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User loggedInUser = getLoggedInUser(request);
        if (loggedInUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String paymentMethod = request.getParameter("paymentMethod");
        String deliveryName = request.getParameter("deliveryName");
        String deliveryPhone = request.getParameter("deliveryPhone");
        String addressLine1 = request.getParameter("deliveryAddressLine1");
        String addressLine2 = request.getParameter("deliveryAddressLine2");
        String city = request.getParameter("deliveryCity");
        String state = request.getParameter("deliveryState");
        String pincode = request.getParameter("deliveryPincode");
        String country = request.getParameter("deliveryCountry");

        int cartId = getCartIdForUser(loggedInUser);
        List<CartItem> allCartItems = cartItemDAO.getCartItemsByCartId(cartId);

        if (allCartItems == null || allCartItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        String[] selectedIdsParam = request.getParameterValues("selectedCartItemIds");
        List<CartItem> itemsToOrder = filterSelectedCartItems(allCartItems, selectedIdsParam);

        if (itemsToOrder.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        List<Integer> selectedItemIds = new ArrayList<>();
        for (CartItem item : itemsToOrder) {
            selectedItemIds.add(item.getCartItemId());
        }

        BigDecimal totalAmount = calculateCartTotal(itemsToOrder);

        Order order = new Order();
        order.setUserId(loggedInUser.getUserId());
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod != null ? paymentMethod : "UPI");
        order.setOrderStatus("Processing");

        order.setDeliveryName(deliveryName != null && !deliveryName.trim().isEmpty() ? deliveryName : loggedInUser.getName());
        order.setDeliveryPhone(deliveryPhone != null && !deliveryPhone.trim().isEmpty() ? deliveryPhone : loggedInUser.getPhone());
        order.setDeliveryAddressLine1(addressLine1 != null && !addressLine1.trim().isEmpty() ? addressLine1 : loggedInUser.getAddressLine1());
        order.setDeliveryAddressLine2(addressLine2 != null ? addressLine2 : loggedInUser.getAddressLine2());
        order.setDeliveryCity(city != null && !city.trim().isEmpty() ? city : loggedInUser.getCity());
        order.setDeliveryState(state != null && !state.trim().isEmpty() ? state : loggedInUser.getState());
        order.setDeliveryPincode(pincode != null && !pincode.trim().isEmpty() ? pincode : loggedInUser.getPincode());
        order.setDeliveryCountry(country != null && !country.trim().isEmpty() ? country : "India");

        try {
            boolean success = orderDAO.createOrder(order, itemsToOrder);

            if (success) {
                for (CartItem orderedItem : itemsToOrder) {
                    cartItemDAO.removeCartItem(orderedItem.getCartItemId());
                }

                if (loggedInUser.getEmail() != null && !loggedInUser.getEmail().trim().isEmpty()) {
                    String orderIdStr = String.valueOf(order.getOrderId());
                    EmailUtil.sendOrderConfirmationAsync(
                        loggedInUser.getEmail(),
                        orderIdStr,
                        totalAmount.doubleValue()
                    );
                }

                String targetPhone = order.getDeliveryPhone();
                if (targetPhone != null && !targetPhone.trim().isEmpty()) {
                    String smsMessage = "Fashion Project: Order #" + order.getOrderId() + " confirmed! Total: ₹" + totalAmount + ". Thank you for shopping with us!";
                    SmsService.sendSmsAsync(targetPhone, smsMessage);
                }

                request.setAttribute("order", order);
                request.setAttribute("orderItems", itemsToOrder);
                request.getRequestDispatcher("/WEB-INF/views/order-success.jsp").forward(request, response);
            } else {
                request.setAttribute("errorMessage", "Failed to process your order. Please try again.");
                attachCheckoutAttributes(request, loggedInUser, itemsToOrder, selectedItemIds, totalAmount);
                request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "An error occurred while processing your order: " + e.getMessage());
            attachCheckoutAttributes(request, loggedInUser, itemsToOrder, selectedItemIds, totalAmount);
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        }
    }

    private List<CartItem> filterSelectedCartItems(List<CartItem> allCartItems, String[] selectedIdsParam) {
        if (selectedIdsParam == null || selectedIdsParam.length == 0) {
            return new ArrayList<>(allCartItems);
        }

        Set<Integer> selectedIds = new HashSet<>();
        for (String rawId : selectedIdsParam) {
            if (rawId != null && !rawId.trim().isEmpty()) {
                try {
                    selectedIds.add(Integer.parseInt(rawId.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (selectedIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<CartItem> filtered = new ArrayList<>();
        for (CartItem item : allCartItems) {
            if (selectedIds.contains(item.getCartItemId())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    private BigDecimal calculateCartTotal(List<CartItem> cartItems) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            BigDecimal itemPrice = BigDecimal.valueOf(item.getPrice());
            BigDecimal itemSubtotal = itemPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemSubtotal);
        }
        return total;
    }

    private void attachCheckoutAttributes(HttpServletRequest request, User user,
                                          List<CartItem> cartItems, List<Integer> selectedCartItemIds,
                                          BigDecimal totalAmount) {
        request.setAttribute("loggedInUser", user);
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("selectedCartItemIds", selectedCartItemIds);
        request.setAttribute("cartTotal", totalAmount);
        request.setAttribute("savedAddresses", loadSavedAddresses(user.getUserId()));
    }

    private List<SavedAddress> loadSavedAddresses(int userId) {
        List<SavedAddress> addresses = new ArrayList<>();
        String sql = "SELECT * FROM user_addresses WHERE user_id = ? ORDER BY is_default DESC, address_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SavedAddress addr = new SavedAddress();
                    addr.setAddressId(rs.getInt("address_id"));
                    addr.setFullName(rs.getString("full_name"));
                    addr.setPhone(rs.getString("phone"));
                    addr.setAddressLine1(rs.getString("address_line1"));
                    addr.setAddressLine2(rs.getString("address_line2"));
                    addr.setCity(rs.getString("city"));
                    addr.setState(rs.getString("state"));
                    addr.setPincode(rs.getString("pincode"));
                    addr.setCountry(rs.getString("country"));
                    addr.setDefaultAddress(rs.getBoolean("is_default"));
                    addresses.add(addr);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return addresses;
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("loggedInUser");
            if (user == null) {
                user = (User) session.getAttribute("user");
            }
            return user;
        }
        return null;
    }

    private int getCartIdForUser(User user) {
        int cartId = -1;
        String queryCartIdSQL = "SELECT cart_id FROM cart WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(queryCartIdSQL)) {
            pstmt.setInt(1, user.getUserId());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    cartId = rs.getInt("cart_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cartId;
    }
}