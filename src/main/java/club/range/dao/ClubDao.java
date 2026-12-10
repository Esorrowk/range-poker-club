package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Club;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Доступ к таблице clubs. */
public class ClubDao {

    private static Club map(ResultSet rs) throws SQLException {
        Club c = new Club();
        c.setId(rs.getInt("id"));
        c.setCity(rs.getString("city"));
        c.setAddress(rs.getString("address"));
        c.setPhone(rs.getString("phone"));
        c.setHours(rs.getString("hours"));
        c.setMain(rs.getInt("is_main") == 1);
        c.setFranchise(rs.getInt("is_franchise") == 1);
        return c;
    }

    public List<Club> listAll() {
        return Jdbc.query("SELECT * FROM clubs ORDER BY is_main DESC, is_franchise, city", ClubDao::map);
    }

    public int create(Club c) {
        return Jdbc.insert("INSERT INTO clubs (city, address, phone, hours, is_main, is_franchise) VALUES (?, ?, ?, ?, ?, ?)",
                c.getCity(), c.getAddress(), c.getPhone(), c.getHours(), c.isMain() ? 1 : 0, c.isFranchise() ? 1 : 0);
    }

    public int countCities() {
        return Jdbc.queryInt("SELECT COUNT(DISTINCT city) FROM clubs");
    }
}
