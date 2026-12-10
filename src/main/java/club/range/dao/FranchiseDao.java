package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.FranchiseRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Доступ к таблице franchise_requests. */
public class FranchiseDao {

    private static FranchiseRequest map(ResultSet rs) throws SQLException {
        FranchiseRequest f = new FranchiseRequest();
        f.setId(rs.getInt("id"));
        f.setName(rs.getString("name"));
        f.setPhone(rs.getString("phone"));
        f.setEmail(rs.getString("email"));
        f.setCity(rs.getString("city"));
        f.setPackageName(rs.getString("package"));
        f.setMessage(rs.getString("message"));
        f.setStatus(rs.getString("status"));
        f.setCreatedAt(rs.getString("created_at"));
        return f;
    }

    public int create(FranchiseRequest f) {
        return Jdbc.insert("INSERT INTO franchise_requests (name, phone, email, city, package, message) VALUES (?, ?, ?, ?, ?, ?)",
                f.getName(), f.getPhone(), f.getEmail(), f.getCity(), f.getPackageName(), f.getMessage());
    }

    public List<FranchiseRequest> listAll() {
        return Jdbc.query("SELECT * FROM franchise_requests ORDER BY status = 'DONE', created_at DESC", FranchiseDao::map);
    }

    public void setStatus(int id, String status) {
        Jdbc.update("UPDATE franchise_requests SET status = ? WHERE id = ?", status, id);
    }

    public int countNew() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM franchise_requests WHERE status = 'NEW'");
    }
}
