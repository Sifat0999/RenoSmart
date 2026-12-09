package com.renosmart.dao;

import com.renosmart.model.Material;
import com.renosmart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO {

    public List<Material> getAllMaterials() throws SQLException {
        String sql = "SELECT material_id, category, material_name, unit_price, coverage_rate, tile_area_sqm, wastage_percent " +
                "FROM materials ORDER BY category, unit_price DESC";
        List<Material> materials = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                materials.add(mapMaterial(rs));
            }
        }
        return materials;
    }

    public List<Material> getMaterialsByCategory(String category) throws SQLException {
        String sql = "SELECT material_id, category, material_name, unit_price, coverage_rate, tile_area_sqm, wastage_percent " +
                "FROM materials WHERE category = ? ORDER BY unit_price DESC";
        List<Material> materials = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    materials.add(mapMaterial(rs));
                }
            }
        }
        return materials;
    }

    public void updateMaterialRates(int materialId, double unitPrice, double coverageRate,
                                    double tileAreaSqm, double wastagePercent) throws SQLException {
        String sql = "UPDATE materials SET unit_price = ?, coverage_rate = ?, tile_area_sqm = ?, wastage_percent = ? " +
                "WHERE material_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, unitPrice);
            stmt.setDouble(2, coverageRate);
            stmt.setDouble(3, tileAreaSqm);
            stmt.setDouble(4, wastagePercent);
            stmt.setInt(5, materialId);
            stmt.executeUpdate();
        }
    }

    public double getLabourRateByServiceType(String serviceType) throws SQLException {
        String sql = "SELECT labour_rate_per_sqm FROM services WHERE service_type = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, serviceType);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("labour_rate_per_sqm");
                }
            }
        }
        return 0.0;
    }

    public int getServiceIdByType(String serviceType) throws SQLException {
        String sql = "SELECT service_id FROM services WHERE service_type = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, serviceType);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("service_id");
                }
            }
        }
        return 1;
    }

    public void updateLabourRate(String serviceType, double newRatePerSqm) throws SQLException {
        String sql = "UPDATE services SET labour_rate_per_sqm = ? WHERE service_type = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newRatePerSqm);
            stmt.setString(2, serviceType);
            stmt.executeUpdate();
        }
    }

    private Material mapMaterial(ResultSet rs) throws SQLException {
        return new Material(
                rs.getInt("material_id"),
                rs.getString("category"),
                rs.getString("material_name"),
                rs.getDouble("unit_price"),
                rs.getDouble("coverage_rate"),
                rs.getDouble("tile_area_sqm"),
                rs.getDouble("wastage_percent")
        );
    }
}