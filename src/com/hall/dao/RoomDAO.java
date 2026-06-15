package com.hall.dao;

import com.hall.model.Room;
import com.hall.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the 'rooms' table in the layered package architecture.
 */
public class RoomDAO {

    public void addRoom(Room room) throws SQLException {
        String query = "INSERT INTO rooms (room_number, block, capacity, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getBlock());
            ps.setInt(3, room.getCapacity());
            ps.setString(4, room.getStatus());
            ps.executeUpdate();
        }
    }

    public List<Room> getAllRooms() throws SQLException {
        List<Room> list = new ArrayList<>();
        String query = "SELECT * FROM rooms ORDER BY room_number ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractRoomFromResultSet(rs));
            }
        }
        return list;
    }

    public List<Room> getAvailableRooms() throws SQLException {
        List<Room> list = new ArrayList<>();
        String query = "SELECT * FROM rooms WHERE status = 'Available' ORDER BY room_number ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractRoomFromResultSet(rs));
            }
        }
        return list;
    }

    public void updateRoom(Room room) throws SQLException {
        String query = "UPDATE rooms SET block = ?, capacity = ?, status = ? WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, room.getBlock());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getStatus());
            ps.setString(4, room.getRoomNumber());
            ps.executeUpdate();
        }
    }

    public void deleteRoom(String roomNumber) throws SQLException {
        String query = "DELETE FROM rooms WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, roomNumber);
            ps.executeUpdate();
        }
    }

    public List<Room> searchRooms(String keyword) throws SQLException {
        List<Room> list = new ArrayList<>();
        String query = "SELECT * FROM rooms WHERE room_number LIKE ? OR block LIKE ? ORDER BY room_number ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractRoomFromResultSet(rs));
                }
            }
        }
        return list;
    }

    public void updateRoomStatus(String roomNumber) throws SQLException {
        String countQuery = "SELECT COUNT(*) FROM allotments WHERE room_number = ?";
        String roomQuery = "SELECT capacity FROM rooms WHERE room_number = ?";
        String updateQuery = "UPDATE rooms SET status = ? WHERE room_number = ?";

        try (Connection conn = DBConnection.getConnection()) {
            int currentAllotted = 0;
            int maxCapacity = 0;

            try (PreparedStatement psCount = conn.prepareStatement(countQuery)) {
                psCount.setString(1, roomNumber);
                try (ResultSet rs = psCount.executeQuery()) {
                    if (rs.next()) {
                        currentAllotted = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement psRoom = conn.prepareStatement(roomQuery)) {
                psRoom.setString(1, roomNumber);
                try (ResultSet rs = psRoom.executeQuery()) {
                    if (rs.next()) {
                        maxCapacity = rs.getInt("capacity");
                    }
                }
            }

            String newStatus = (currentAllotted >= maxCapacity) ? "Full" : "Available";

            try (PreparedStatement psUpdate = conn.prepareStatement(updateQuery)) {
                psUpdate.setString(1, newStatus);
                psUpdate.setString(2, roomNumber);
                psUpdate.executeUpdate();
            }
        }
    }

    private Room extractRoomFromResultSet(ResultSet rs) throws SQLException {
        return new Room(
            rs.getString("room_number"),
            rs.getString("block"),
            rs.getInt("capacity"),
            rs.getString("status")
        );
    }
}
