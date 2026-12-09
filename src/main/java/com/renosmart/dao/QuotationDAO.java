package com.renosmart.dao;

import com.renosmart.model.Quotation;
import com.renosmart.model.RenovationService;
import com.renosmart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuotationDAO {

    public Quotation saveQuotation(int projectId, RenovationService service) throws SQLException {
        String insertQuoteSql = "INSERT INTO quotations (quote_code, project_id, total_material_cost, total_labour_cost, grand_total) " +
                "VALUES (?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO quotation_items (quote_id, room_id, service_id, material_id, coats_or_layers, calculated_quantity, subtotal) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateProjectSql = "UPDATE projects SET status = 'Quoted' WHERE project_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            String quoteCode = generateNextQuoteCode(conn);
            double materialCost = service.calculateMaterialCost();
            double labourCost = service.calculateLabourCost();
            double grandTotal = service.calculateTotalCost();

            int generatedQuoteId = 0;
            try (PreparedStatement quoteStmt = conn.prepareStatement(insertQuoteSql, Statement.RETURN_GENERATED_KEYS)) {
                quoteStmt.setString(1, quoteCode);
                quoteStmt.setInt(2, projectId);
                quoteStmt.setDouble(3, materialCost);
                quoteStmt.setDouble(4, labourCost);
                quoteStmt.setDouble(5, grandTotal);
                quoteStmt.executeUpdate();

                try (ResultSet keys = quoteStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedQuoteId = keys.getInt(1);
                    }
                }
            }

            try (PreparedStatement itemStmt = conn.prepareStatement(insertItemSql)) {
                itemStmt.setInt(1, generatedQuoteId);
                itemStmt.setInt(2, service.getRoom().getRoomId());
                itemStmt.setInt(3, service.getServiceId());
                itemStmt.setInt(4, service.getMaterial().getMaterialId());
                itemStmt.setInt(5, service.getLayersOrCoats());
                itemStmt.setDouble(6, service.calculateMaterialQuantity());
                itemStmt.setDouble(7, grandTotal);
                itemStmt.executeUpdate();
            }

            try (PreparedStatement projStmt = conn.prepareStatement(updateProjectSql)) {
                projStmt.setInt(1, projectId);
                projStmt.executeUpdate();
            }

            conn.commit();
            return new Quotation(generatedQuoteId, quoteCode, projectId,
                    service.getRoom().getRoomName(), null, materialCost, labourCost, grandTotal,
                    new Timestamp(System.currentTimeMillis()));

        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Quotation> getQuotationsByUser(int userId) throws SQLException {
        String sql = "SELECT q.quote_id, q.quote_code, q.project_id, p.project_name, c.customer_name, " +
                "q.total_material_cost, q.total_labour_cost, q.grand_total, q.created_at " +
                "FROM quotations q " +
                "JOIN projects p ON q.project_id = p.project_id " +
                "LEFT JOIN customers c ON p.customer_id = c.customer_id " +
                "WHERE p.user_id = ? ORDER BY q.quote_id DESC";
        List<Quotation> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Quotation(
                            rs.getInt("quote_id"),
                            rs.getString("quote_code"),
                            rs.getInt("project_id"),
                            rs.getString("project_name"),
                            rs.getString("customer_name"),
                            rs.getDouble("total_material_cost"),
                            rs.getDouble("total_labour_cost"),
                            rs.getDouble("grand_total"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        }
        return list;
    }

    private String generateNextQuoteCode(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(quote_id), 0) + 1 AS next_id FROM quotations";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            int next = rs.next() ? rs.getInt("next_id") : 1;
            return String.format("RS-%03d", next);
        }
    }
}