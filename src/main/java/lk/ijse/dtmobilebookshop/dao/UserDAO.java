package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.User;
import lk.ijse.dtmobilebookshop.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private final Connection connection;

    public UserDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }


    public boolean saveUser(User user, String plainPassword)
            throws Exception {

        String sql = "INSERT INTO `user` "
                + "(username, password_hash, role, email) "
                + "VALUES (?, ?, ?, ?)";

        String hashedPassword =
                PasswordUtil.hashPassword(plainPassword);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, hashedPassword);
            ps.setString(3, user.getRole());
            ps.setString(4, user.getEmail());

            return ps.executeUpdate() > 0;
        }
    }


    public User loginUser(
            String username,
            String password,
            String role) throws SQLException {

        String sql = "SELECT * FROM `user` WHERE username = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("password_hash");

                    String storedRole =
                            rs.getString("role");

                    if (storedHash != null
                            && storedRole.equals(role)
                            && PasswordUtil.verifyPassword(
                                    password, storedHash)) {

                        Timestamp timestamp =
                                rs.getTimestamp("created_at");

                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                storedHash,
                                storedRole,
                                rs.getString("email"),
                                timestamp != null
                                        ? timestamp.toLocalDateTime()
                                        : null
                        );
                    }
                }
            }
        }

        return null;
    }


    public boolean updateUser(User user) throws SQLException {

        String sql = "UPDATE `user` SET "
                + "username = ?, role = ?, email = ? "
                + "WHERE user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getRole());
            ps.setString(3, user.getEmail());
            ps.setInt(4, user.getUserId());

            return ps.executeUpdate() > 0;
        }
    }


    public boolean updatePassword(
            int userId, String newPassword) throws Exception {

        String sql = "UPDATE `user` SET password_hash = ? "
                + "WHERE user_id = ?";

        String hashedPassword =
                PasswordUtil.hashPassword(newPassword);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }


    public boolean deleteUser(int userId) throws SQLException {

        String sql = "DELETE FROM `user` WHERE user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            return ps.executeUpdate() > 0;
        }
    }


    public List<User> getAllUsers() throws SQLException {

        List<User> userList = new ArrayList<>();

        String sql = "SELECT * FROM `user`";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("created_at");

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("email"),
                        timestamp != null
                                ? timestamp.toLocalDateTime()
                                : null
                );

                userList.add(user);
            }
        }

        return userList;
    }

 
    public List<User> searchUser(String searchText)
            throws SQLException {

        List<User> userList = new ArrayList<>();

        String sql = "SELECT * FROM `user` "
                + "WHERE username LIKE ? OR role LIKE ? OR email LIKE ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            String search = "%" + searchText + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    User user = new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("role"),
                            rs.getString("email"),
                            timestamp != null
                                    ? timestamp.toLocalDateTime()
                                    : null
                    );

                    userList.add(user);
                }
            }
        }

        return userList;
    }
}
