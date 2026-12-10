package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.ChipPackage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице chip_packages. */
public class PackageDao {

    private static ChipPackage map(ResultSet rs) throws SQLException {
        ChipPackage p = new ChipPackage();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setChips(rs.getInt("chips"));
        p.setBonusChips(rs.getInt("bonus_chips"));
        p.setPriceRub(rs.getInt("price_rub"));
        p.setDescription(rs.getString("description"));
        p.setPopular(rs.getInt("popular") == 1);
        p.setActive(rs.getInt("active") == 1);
        return p;
    }

    public List<ChipPackage> listActive() {
        return Jdbc.query("SELECT * FROM chip_packages WHERE active = 1 ORDER BY price_rub", PackageDao::map);
    }

    public Optional<ChipPackage> findActive(int id) {
        return Jdbc.queryOne("SELECT * FROM chip_packages WHERE id = ? AND active = 1", PackageDao::map, id);
    }

    public int create(ChipPackage p) {
        return Jdbc.insert("""
                INSERT INTO chip_packages (name, chips, bonus_chips, price_rub, description, popular)
                VALUES (?, ?, ?, ?, ?, ?)""",
                p.getName(), p.getChips(), p.getBonusChips(), p.getPriceRub(), p.getDescription(),
                p.isPopular() ? 1 : 0);
    }
}
