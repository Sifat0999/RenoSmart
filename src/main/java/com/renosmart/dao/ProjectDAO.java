package com.renosmart.dao;

import com.renosmart.model.Project;
import com.renosmart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

    public List<Project> getProjectsByUser(int userId) throws SQLException {
        String sql = "SELECT project_id, user_id, customer_id, project_name, budget, status " +
                "FROM projects WHERE user_id = ? ORDER BY project_id DESC";
        List<Project> projects = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int custId = rs.getInt("customer_id");
                    Integer customerId = rs.wasNull() ? null : custId;

                    projects.add(new Project(
                            rs.getInt("project_id"),
                            rs.getInt("user_id"),
                            customerId,
                            rs.getString("project_name"),
                            rs.getDouble("budget"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return projects;
    }

    public Project createProject(Project project) throws SQLException {
        String sql = "INSERT INTO projects (user_id, customer_id, project_name, budget, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, project.getUserId());
            if (project.getCustomerId() != null) {
                stmt.setInt(2, project.getCustomerId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, project.getProjectName());
            stmt.setDouble(4, project.getBudget());
            stmt.setString(5, project.getStatus());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    project.setProjectId(keys.getInt(1));
                }
            }
        }
        return project;
    }

    public void updateProjectStatus(int projectId, String status) throws SQLException {
        String sql = "UPDATE projects SET status = ? WHERE project_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, projectId);
            stmt.executeUpdate();
        }
    }
}