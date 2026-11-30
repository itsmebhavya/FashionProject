package com.fashionproject.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fashionproject.dao.OrderDAO;
import com.fashionproject.model.CartItem;
import com.fashionproject.model.Order;
import com.fashionproject.model.OrderItem;
import com.fashionproject.util.DBConnection;

public class OrderDAOImpl implements OrderDAO {

    private static final String INSERT_ORDER_SQL =
            "INSERT INTO orders " +
            "(user_id, total_amount, payment_method, order_status, " +
            " delivery_name, delivery_phone, address_line1, " +
            " address_line2, city, state, " +
            " pincode, country) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String GET_ORDER_BY_ID_SQL =
            "SELECT * FROM orders " +
            "WHERE order_id = ?";

    private static final String GET_ORDERS_BY_USER_ID_SQL =
            "SELECT * FROM orders " +
            "WHERE user_id = ? " +
            "ORDER BY order_date DESC";

    private static final String GET_ALL_ORDERS_SQL =
            "SELECT * FROM orders " +
            "ORDER BY order_date DESC";

    private static final String UPDATE_ORDER_STATUS_SQL =
            "UPDATE orders " +
            "SET order_status = ? " +
            "WHERE order_id = ?";

    private static final String SELECT_ORDER_FOR_CANCEL_SQL =
            "SELECT order_status FROM orders " +
            "WHERE order_id = ? AND user_id = ? FOR UPDATE";

    private static final String SELECT_ORDER_ITEMS_FOR_RESTORE_SQL =
            "SELECT variant_id, quantity FROM order_items " +
            "WHERE order_id = ? AND variant_id IS NOT NULL";

    private static final String RESTORE_VARIANT_STOCK_SQL =
            "UPDATE product_variants " +
            "SET stock_quantity = stock_quantity + ? " +
            "WHERE variant_id = ?";

    private static final String DEDUCT_VARIANT_STOCK_SQL =
            "UPDATE product_variants " +
            "SET stock_quantity = stock_quantity - ? " +
            "WHERE variant_id = ? AND stock_quantity >= ?";

    private static final String CANCEL_ORDER_SQL =
            "UPDATE orders " +
            "SET order_status = 'CANCELLED' " +
            "WHERE order_id = ? AND user_id = ? AND UPPER(order_status) IN ('PENDING', 'CONFIRMED', 'PROCESSING')";

    private static final String DELETE_ORDER_SQL =
            "DELETE FROM orders " +
            "WHERE order_id = ?";

    private static final String GET_ORDER_ITEMS_SQL =
            "SELECT oi.*, p.product_id AS product_id, p.product_name AS product_name, p.image_url AS image_url " +
            "FROM order_items oi " +
            "LEFT JOIN product_variants v ON oi.variant_id = v.variant_id " +
            "LEFT JOIN products p ON v.product_id = p.product_id " +
            "WHERE oi.order_id = ?";

    @Override
    public int saveOrder(Order order) throws Exception {
        int generatedId = -1;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(
                             INSERT_ORDER_SQL,
                             Statement.RETURN_GENERATED_KEYS)) {

            bindOrderParameters(preparedStatement, order);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        generatedId = resultSet.getInt(1);
                        order.setOrderId(generatedId);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        return generatedId;
    }

    @Override
    public boolean createOrder(Order order, List<CartItem> cartItems) {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            int orderId = -1;
            try (PreparedStatement orderStmt = connection.prepareStatement(INSERT_ORDER_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindOrderParameters(orderStmt, order);

                int affectedRows = orderStmt.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet rs = orderStmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            orderId = rs.getInt(1);
                            order.setOrderId(orderId);
                        }
                    }
                }
            }

            if (orderId == -1) {
                connection.rollback();
                return false;
            }

            String itemSql = "INSERT INTO order_items (order_id, variant_id, quantity, price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement itemStmt = connection.prepareStatement(itemSql)) {
                for (CartItem item : cartItems) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getVariantId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setBigDecimal(4, BigDecimal.valueOf(item.getPrice()));
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            try (PreparedStatement stockStmt = connection.prepareStatement(DEDUCT_VARIANT_STOCK_SQL)) {
                for (CartItem item : cartItems) {
                    stockStmt.setInt(1, item.getQuantity());
                    stockStmt.setInt(2, item.getVariantId());
                    stockStmt.setInt(3, item.getQuantity());
                    stockStmt.addBatch();
                }
                int[] stockResults = stockStmt.executeBatch();
                for (int updated : stockResults) {
                    if (updated == 0) {
                        connection.rollback();
                        return false;
                    }
                }
            }

            connection.commit();
            return true;

        } catch (Exception e) {
            rollbackQuietly(connection);
            e.printStackTrace();
            return false;
        } finally {
            resetAndCloseQuietly(connection);
        }
    }

    @Override
    public boolean placeOrder(Order order) {
        try {
            return saveOrder(order) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Order getOrderById(int orderId) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(GET_ORDER_BY_ID_SQL)) {

            preparedStatement.setInt(1, orderId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToOrder(connection, resultSet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(GET_ORDERS_BY_USER_ID_SQL)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapResultSetToOrder(connection, resultSet));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(GET_ALL_ORDERS_SQL);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                orders.add(mapResultSetToOrder(connection, resultSet));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public boolean updateOrderStatus(int orderId, String orderStatus) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(UPDATE_ORDER_STATUS_SQL)) {

            preparedStatement.setString(1, orderStatus);
            preparedStatement.setInt(2, orderId);

            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean cancelOrder(int orderId, int userId) {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            String currentStatus = null;
            try (PreparedStatement selectPs = connection.prepareStatement(SELECT_ORDER_FOR_CANCEL_SQL)) {
                selectPs.setInt(1, orderId);
                selectPs.setInt(2, userId);
                try (ResultSet rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        currentStatus = rs.getString("order_status");
                    }
                }
            }

            if (currentStatus == null) {
                connection.rollback();
                return false;
            }

            String normalizedStatus = currentStatus.trim().toUpperCase();
            if (!"PENDING".equals(normalizedStatus)
                    && !"CONFIRMED".equals(normalizedStatus)
                    && !"PROCESSING".equals(normalizedStatus)) {
                connection.rollback();
                return false;
            }

            List<int[]> itemsToRestore = new ArrayList<>();
            try (PreparedStatement itemsPs = connection.prepareStatement(SELECT_ORDER_ITEMS_FOR_RESTORE_SQL)) {
                itemsPs.setInt(1, orderId);
                try (ResultSet rs = itemsPs.executeQuery()) {
                    while (rs.next()) {
                        int variantId = rs.getInt("variant_id");
                        int quantity = rs.getInt("quantity");
                        if (variantId > 0 && quantity > 0) {
                            itemsToRestore.add(new int[] { variantId, quantity });
                        }
                    }
                }
            }

            if (!itemsToRestore.isEmpty()) {
                try (PreparedStatement restorePs = connection.prepareStatement(RESTORE_VARIANT_STOCK_SQL)) {
                    for (int[] item : itemsToRestore) {
                        restorePs.setInt(1, item[1]);
                        restorePs.setInt(2, item[0]);
                        restorePs.addBatch();
                    }
                    int[] restoreResults = restorePs.executeBatch();
                    for (int updated : restoreResults) {
                        if (updated == 0) {
                            connection.rollback();
                            return false;
                        }
                    }
                }
            }

            int updatedRows;
            try (PreparedStatement updatePs = connection.prepareStatement(CANCEL_ORDER_SQL)) {
                updatePs.setInt(1, orderId);
                updatePs.setInt(2, userId);
                updatedRows = updatePs.executeUpdate();
            }

            if (updatedRows > 0) {
                connection.commit();
                return true;
            } else {
                connection.rollback();
                return false;
            }

        } catch (Exception e) {
            rollbackQuietly(connection);
            e.printStackTrace();
            return false;
        } finally {
            resetAndCloseQuietly(connection);
        }
    }

    @Override
    public boolean deleteOrder(int orderId) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(DELETE_ORDER_SQL)) {

            preparedStatement.setInt(1, orderId);

            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void bindOrderParameters(PreparedStatement preparedStatement, Order order) throws SQLException {
        preparedStatement.setInt(1, order.getUserId());
        preparedStatement.setBigDecimal(2, order.getTotalAmount());
        preparedStatement.setString(3, order.getPaymentMethod());
        preparedStatement.setString(4, order.getOrderStatus());
        preparedStatement.setString(5, order.getDeliveryName());
        preparedStatement.setString(6, order.getDeliveryPhone());
        preparedStatement.setString(7, order.getDeliveryAddressLine1());
        preparedStatement.setString(8, order.getDeliveryAddressLine2());
        preparedStatement.setString(9, order.getDeliveryCity());
        preparedStatement.setString(10, order.getDeliveryState());
        preparedStatement.setString(11, order.getDeliveryPincode());
        preparedStatement.setString(12, order.getDeliveryCountry());
    }

    private Order mapResultSetToOrder(Connection connection, ResultSet resultSet) throws Exception {
        Order order = new Order();

        int orderId = resultSet.getInt("order_id");
        order.setOrderId(orderId);
        order.setUserId(resultSet.getInt("user_id"));
        order.setOrderDate(resultSet.getTimestamp("order_date"));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        order.setPaymentMethod(resultSet.getString("payment_method"));
        order.setOrderStatus(resultSet.getString("order_status"));

        order.setDeliveryName(resultSet.getString("delivery_name"));
        order.setDeliveryPhone(resultSet.getString("delivery_phone"));
        order.setDeliveryAddressLine1(resultSet.getString("address_line1"));
        order.setDeliveryAddressLine2(resultSet.getString("address_line2"));
        order.setDeliveryCity(resultSet.getString("city"));
        order.setDeliveryState(resultSet.getString("state"));
        order.setDeliveryPincode(resultSet.getString("pincode"));
        order.setDeliveryCountry(resultSet.getString("country"));

        order.setOrderItems(getOrderItemsForOrder(connection, orderId));

        return order;
    }

    private List<OrderItem> getOrderItemsForOrder(Connection connection, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_ORDER_ITEMS_SQL)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setVariantId(rs.getInt("variant_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setPrice(rs.getBigDecimal("price"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setImageUrl(rs.getString("image_url"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private void rollbackQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void resetAndCloseQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}