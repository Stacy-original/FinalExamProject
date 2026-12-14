package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresRoleRepository implements RoleRepository {

    private final String url;
    private final String user;
    private final String password;

    public PostgresRoleRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public List<Role> findAll() {
        String sql = "SELECT * FROM role ORDER BY id";
        List<Role> roles = new ArrayList<>();
        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                roles.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return roles;
    }

    @Override
    public Optional<Role> findById(int id) {
        String sql = "SELECT * FROM role WHERE id = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Role create(Role role) {
        String sql = "INSERT INTO role (name, description, access_level, can_manage_courses) "
                   + "VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindFields(ps, role);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                role.setId(rs.getInt("id"));
            }
            return role;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Role role) {
        String sql = "UPDATE role SET name = ?, description = ?, access_level = ?, can_manage_courses = ? "
                   + "WHERE id = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindFields(ps, role);
            ps.setInt(5, role.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(int id) {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM role WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void bindFields(PreparedStatement ps, Role role) throws SQLException {
            ps.setString(1, role.getName());
            ps.setString(2, role.getDescription());
            ps.setInt(3, role.getAccessLevel());
            ps.setBoolean(4, role.isCanManageCourses());
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        return new Role(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getInt("access_level"),
                rs.getBoolean("can_manage_courses"));
    }
}
