package com.renosmart.dao;

import com.renosmart.model.Room;
import com.renosmart.util.DatabaseConnection;

import java.sql.*;

public class RoomDAO {

    public Room getRoomByProject(int projectId) throws SQLException {
        String sql = "SELECT room_id, project_id, room_name, length_m, width_m, height_m, door_area_sqm, window_area_sqm " +
                "FROM rooms WHERE project_id = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Room(
                            rs.getInt("room_id"),
                            rs.getInt("project_id"),
                            rs.getString("room_name"),
                            rs.getDouble("length_m"),
                            rs.getDouble("width_m"),
                            rs.getDouble("height_m"),
                            rs.getDouble("door_area_sqm"),
                            rs.getDouble("window_area_sqm")
                    );
                }
            }
        }
        return null;
    }

    public Room saveOrUpdateRoom(Room room) throws SQLException {
        Room existing = getRoomByProject(room.getProjectId());

        if (existing == null) {
            String insertSql = "INSERT INTO rooms (project_id, room_name, length_m, width_m, height_m, door_area_sqm, window_area_sqm) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setInt(1, room.getProjectId());
                stmt.setString(2, room.getRoomName());
                stmt.setDouble(3, room.getLengthM());
                stmt.setDouble(4, room.getWidthM());
                stmt.setDouble(5, room.getHeightM());
                stmt.setDouble(6, room.getDoorAreaSqm());
                stmt.setDouble(7, room.getWindowAreaSqm());
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        room.setRoomId(keys.getInt(1));
                    }
                }
            }
        } else {
            room.setRoomId(existing.getRoomId());
            String updateSql = "UPDATE rooms SET room_name = ?, length_m = ?, width_m = ?, height_m = ?, " +
                    "door_area_sqm = ?, window_area_sqm = ? WHERE room_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(updateSql)) {

                stmt.setString(1, room.getRoomName());
                stmt.setDouble(2, room.getLengthM());
                stmt.setDouble(3, room.getWidthM());
                stmt.setDouble(4, room.getHeightM());
                stmt.setDouble(5, room.getDoorAreaSqm());
                stmt.setDouble(6, room.getWindowAreaSqm());
                stmt.setInt(7, room.getRoomId());
                stmt.executeUpdate();
            }
        }
        return room;
    }
}