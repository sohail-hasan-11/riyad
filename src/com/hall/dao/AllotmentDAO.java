package com.hall.dao;

import com.hall.model.Allotment;
import com.hall.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the 'allotments' table in the layered package architecture.
 */
public class AllotmentDAO {

    private final RoomDAO roomDAO;

    public AllotmentDAO() {
        this.roomDAO = new RoomDAO();
    }

    public void addAllotment(Allotment allotment) throws SQLException {
        String query = "INSERT INTO allotments (student_id, student_name, room_number, allotment_date, fees_status) " +
                       "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, allotment.getStudentId());
            ps.setString(2, allotment.getStudentName());
            ps.setString(3, allotment.getRoomNumber());
            ps.setDate(4, allotment.getAllotmentDate());
            ps.setString(5, allotment.getFeesStatus());
            ps.executeUpdate();
        }
        roomDAO.updateRoomStatus(allotment.getRoomNumber());
    }

    public List<Allotment> getAllAllotments() throws SQLException {
        List<Allotment> list = new ArrayList<>();
        String query = "SELECT * FROM allotments ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractAllotmentFromResultSet(rs));
            }
        }
        return list;
    }

    public void updateAllotment(Allotment allotment, String oldRoomNumber) throws SQLException {
        String query = "UPDATE allotments SET student_id = ?, student_name = ?, room_number = ?, " +
                       "allotment_date = ?, fees_status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, allotment.getStudentId());
            ps.setString(2, allotment.getStudentName());
            ps.setString(3, allotment.getRoomNumber());
            ps.setDate(4, allotment.getAllotmentDate());
            ps.setString(5, allotment.getFeesStatus());
            ps.setInt(6, allotment.getId());
            ps.executeUpdate();
        }
        roomDAO.updateRoomStatus(allotment.getRoomNumber());
        if (oldRoomNumber != null && !oldRoomNumber.equals(allotment.getRoomNumber())) {
            roomDAO.updateRoomStatus(oldRoomNumber);
        }
    }

    public void deleteAllotment(int id, String roomNumber) throws SQLException {
        String query = "DELETE FROM allotments WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        if (roomNumber != null) {
            roomDAO.updateRoomStatus(roomNumber);
        }
    }

    public List<Allotment> searchAllotments(String keyword) throws SQLException {
        List<Allotment> list = new ArrayList<>();
        String query = "SELECT * FROM allotments WHERE " +
                       "student_id LIKE ? OR " +
                       "student_name LIKE ? OR " +
                       "room_number LIKE ? ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractAllotmentFromResultSet(rs));
                }
            }
        }
        return list;
    }

    public String getNextStudentId() throws SQLException {
        String query = "SELECT student_id FROM allotments ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                String lastId = rs.getString("student_id");
                if (lastId != null && lastId.startsWith("STU-")) {
                    try {
                        int num = Integer.parseInt(lastId.substring(4));
                        return "STU-" + (num + 1);
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            }
        }
        return "STU-2001";
    }

    private Allotment extractAllotmentFromResultSet(ResultSet rs) throws SQLException {
        return new Allotment(
            rs.getInt("id"),
            rs.getString("student_id"),
            rs.getString("student_name"),
            rs.getString("room_number"),
            rs.getDate("allotment_date"),
            rs.getString("fees_status")
        );
    }
}
