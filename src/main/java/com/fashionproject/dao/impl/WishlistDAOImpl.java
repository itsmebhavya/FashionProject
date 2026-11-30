package com.fashionproject.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.fashionproject.dao.WishlistDAO;
import com.fashionproject.model.WishlistItem;
import com.fashionproject.util.DBConnection;

public class WishlistDAOImpl implements WishlistDAO {

    private static final String ADD_WISHLIST_SQL =
        "INSERT INTO wishlist (user_id, variant_id) VALUES (?, ?) " +
        "ON DUPLICATE KEY UPDATE created_at = created_at";

    private static final String REMOVE_WISHLIST_BY_VARIANT_SQL =
        "DELETE FROM wishlist WHERE user_id = ? AND variant_id = ?";

    private static final String REMOVE_WISHLIST_BY_ID_SQL =
        "DELETE FROM wishlist WHERE wishlist_id = ? AND user_id = ?";

    private static final String CHECK_WISHLIST_SQL =
        "SELECT 1 FROM wishlist WHERE user_id = ? AND variant_id = ? LIMIT 1";

    private static final String GET_WISHLIST_BY_USER_SQL =
        "SELECT w.wishlist_id, w.user_id, w.variant_id, w.created_at, " +
        "       pv.product_id, pv.size, pv.color AS variant_color, pv.stock_quantity, " +
        "       p.product_name, p.brand, p.price, p.color AS product_color, p.image_url " +
        "FROM wishlist w " +
        "JOIN product_variants pv ON w.variant_id = pv.variant_id " +
        "JOIN products p ON pv.product_id = p.product_id " +
        "WHERE w.user_id = ? " +
        "ORDER BY w.created_at DESC, w.wishlist_id DESC";

    private static final String COUNT_WISHLIST_SQL =
        "SELECT COUNT(*) FROM wishlist WHERE user_id = ?";

    @Override
    public boolean addToWishlist(int userId, int variantId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ADD_WISHLIST_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            return ps.executeUpdate() >= 1;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeFromWishlist(int userId, int variantId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(REMOVE_WISHLIST_BY_VARIANT_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeWishlistItemById(int wishlistId, int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(REMOVE_WISHLIST_BY_ID_SQL)) {
            ps.setInt(1, wishlistId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean isInWishlist(int userId, int variantId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CHECK_WISHLIST_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<WishlistItem> getWishlistByUserId(int userId) {
        List<WishlistItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_WISHLIST_BY_USER_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WishlistItem item = new WishlistItem();
                    item.setWishlistId(rs.getInt("wishlist_id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setVariantId(rs.getInt("variant_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setBrand(rs.getString("brand"));
                    item.setPrice(rs.getBigDecimal("price"));
                    item.setSize(rs.getString("size"));

                    String variantColor = rs.getString("variant_color");
                    String productColor = rs.getString("product_color");
                    item.setColor((variantColor != null && !variantColor.isEmpty()) ? variantColor : productColor);

                    item.setImageUrl(rs.getString("image_url"));
                    item.setStockQuantity(rs.getInt("stock_quantity"));
                    item.setCreatedAt(rs.getTimestamp("created_at"));
                    items.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    public int getWishlistCount(int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_WISHLIST_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}