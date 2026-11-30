package com.fashionproject.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashionproject.model.User;
import com.fashionproject.util.DBConnection;

@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        if ("remove".equals(action)) {
            removeItem(request, user.getUserId());
            response.sendRedirect(request.getContextPath() + "/wishlist");
            return;
        } else if ("add".equals(action)) {
            addItem(request, user.getUserId());
            response.sendRedirect(request.getContextPath() + "/wishlist");
            return;
        }

        List<WishlistItem> wishlistItems = new ArrayList<>();

        String fullSql = "SELECT w.wishlist_id, w.variant_id, p.product_name, p.image_url, pv.size, p.price " +
                         "FROM wishlist w " +
                         "JOIN product_variants pv ON w.variant_id = pv.variant_id " +
                         "JOIN products p ON pv.product_id = p.product_id " +
                         "WHERE w.user_id = ? " +
                         "ORDER BY w.wishlist_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(fullSql)) {
            pstmt.setInt(1, user.getUserId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    WishlistItem item = new WishlistItem();
                    item.setWishlistId(rs.getInt("wishlist_id"));
                    item.setVariantId(rs.getInt("variant_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setImageUrl(rs.getString("image_url"));
                    item.setSize(rs.getString("size"));
                    item.setPrice(rs.getBigDecimal("price"));
                    wishlistItems.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("wishlistItems", wishlistItems);
        request.getRequestDispatcher("/WEB-INF/views/wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        if ("remove".equals(action)) {
            removeItem(request, user.getUserId());
            response.sendRedirect(request.getContextPath() + "/wishlist");
            return;
        } else if ("add".equals(action)) {
            addItem(request, user.getUserId());
            response.sendRedirect(request.getContextPath() + "/wishlist");
            return;
        } else if ("moveToCart".equals(action)) {
            moveItemToCart(request, user.getUserId());
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        doGet(request, response);
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        return user;
    }

    private void addItem(HttpServletRequest request, int userId) {
        try {
            int variantId = Integer.parseInt(request.getParameter("variantId"));
            String checkSql = "SELECT wishlist_id FROM wishlist WHERE user_id = ? AND variant_id = ?";
            String insertSql = "INSERT INTO wishlist (user_id, variant_id) VALUES (?, ?)";

            try (Connection conn = DBConnection.getConnection()) {
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setInt(1, userId);
                    checkStmt.setInt(2, variantId);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (!rs.next()) {
                            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                                insertStmt.setInt(1, userId);
                                insertStmt.setInt(2, variantId);
                                insertStmt.executeUpdate();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void removeItem(HttpServletRequest request, int userId) {
        try {
            int wishlistId = Integer.parseInt(request.getParameter("wishlistId"));
            String sql = "DELETE FROM wishlist WHERE wishlist_id = ? AND user_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, wishlistId);
                pstmt.setInt(2, userId);
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void moveItemToCart(HttpServletRequest request, int userId) {
        try {
            int variantId = Integer.parseInt(request.getParameter("variantId"));
            String wishlistIdStr = request.getParameter("wishlistId");

            String getCartSql = "SELECT cart_id FROM cart WHERE user_id = ?";
            String createCartSql = "INSERT INTO cart (user_id) VALUES (?)";
            String getItemSql = "SELECT cart_item_id, quantity FROM cart_items WHERE cart_id = ? AND variant_id = ?";
            String updateItemSql = "UPDATE cart_items SET quantity = ? WHERE cart_item_id = ?";
            String insertItemSql = "INSERT INTO cart_items (cart_id, variant_id, quantity) VALUES (?, ?, 1)";
            String deleteWishlistSql = (wishlistIdStr != null && !wishlistIdStr.trim().isEmpty())
                    ? "DELETE FROM wishlist WHERE wishlist_id = ? AND user_id = ?"
                    : "DELETE FROM wishlist WHERE user_id = ? AND variant_id = ?";

            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);

                int cartId = -1;
                try (PreparedStatement ps = conn.prepareStatement(getCartSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            cartId = rs.getInt("cart_id");
                        }
                    }
                }

                if (cartId == -1) {
                    try (PreparedStatement ps = conn.prepareStatement(createCartSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                cartId = keys.getInt(1);
                            }
                        }
                    }
                }

                if (cartId != -1) {
                    int existingId = -1;
                    int existingQty = 0;
                    try (PreparedStatement ps = conn.prepareStatement(getItemSql)) {
                        ps.setInt(1, cartId);
                        ps.setInt(2, variantId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                existingId = rs.getInt("cart_item_id");
                                existingQty = rs.getInt("quantity");
                            }
                        }
                    }

                    if (existingId != -1) {
                        try (PreparedStatement ps = conn.prepareStatement(updateItemSql)) {
                            ps.setInt(1, existingQty + 1);
                            ps.setInt(2, existingId);
                            ps.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement ps = conn.prepareStatement(insertItemSql)) {
                            ps.setInt(1, cartId);
                            ps.setInt(2, variantId);
                            ps.executeUpdate();
                        }
                    }

                    try (PreparedStatement ps = conn.prepareStatement(deleteWishlistSql)) {
                        if (wishlistIdStr != null && !wishlistIdStr.trim().isEmpty()) {
                            ps.setInt(1, Integer.parseInt(wishlistIdStr));
                            ps.setInt(2, userId);
                        } else {
                            ps.setInt(1, userId);
                            ps.setInt(2, variantId);
                        }
                        ps.executeUpdate();
                    }
                }

                conn.commit();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class WishlistItem {
        private int wishlistId;
        private int variantId;
        private String productName;
        private String imageUrl;
        private String size;
        private java.math.BigDecimal price;

        public int getWishlistId() { return wishlistId; }
        public void setWishlistId(int wishlistId) { this.wishlistId = wishlistId; }
        public int getVariantId() { return variantId; }
        public void setVariantId(int variantId) { this.variantId = variantId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getSize() { return size; }
        public void setSize(String size) { this.size = size; }
        public java.math.BigDecimal getPrice() { return price; }
        public void setPrice(java.math.BigDecimal price) { this.price = price; }
    }
}