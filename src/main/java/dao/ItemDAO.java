package dao;

import model.Item;
import model.StatRow;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public List<Item> search(String keyword, String categoryId) throws Exception {
        List<Item> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT i.id, i.name, i.gender, i.created_date, i.amount, i.category_id, c.name AS category_name " +
            "FROM item i JOIN category c ON i.category_id = c.id WHERE 1=1 "
        );

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null && !categoryId.trim().isEmpty();

        if (hasKeyword) {
            sql.append("AND (i.id LIKE ? OR i.name LIKE ?) ");
        }
        if (hasCategory) {
            sql.append("AND i.category_id = ? ");
        }
        sql.append("ORDER BY i.id");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (hasCategory) {
                ps.setString(idx++, categoryId.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("created_date"),
                        rs.getDouble("amount"),
                        rs.getString("category_id")
                    );
                    item.setCategoryName(rs.getString("category_name"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public Item getById(String id) throws Exception {
        String sql = "SELECT i.id, i.name, i.gender, i.created_date, i.amount, i.category_id, c.name AS category_name " +
                     "FROM item i JOIN category c ON i.category_id = c.id WHERE i.id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("created_date"),
                        rs.getDouble("amount"),
                        rs.getString("category_id")
                    );
                    item.setCategoryName(rs.getString("category_name"));
                    return item;
                }
            }
        }
        return null;
    }

    public boolean insert(Item item) throws Exception {
        String sql = "INSERT INTO item (id, name, gender, created_date, amount, category_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getGender());
            ps.setString(4, item.getCreatedDate());
            ps.setDouble(5, item.getAmount());
            ps.setString(6, item.getCategoryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Item item) throws Exception {
        String sql = "UPDATE item SET name = ?, gender = ?, created_date = ?, amount = ?, category_id = ? WHERE id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getGender());
            ps.setString(3, item.getCreatedDate());
            ps.setDouble(4, item.getAmount());
            ps.setString(5, item.getCategoryId());
            ps.setString(6, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws Exception {
        String sql = "DELETE FROM item WHERE id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Mau thong ke GROUP BY + SUM + ORDER BY DESC (giong de Test888)
    public List<StatRow> getStatsByCategory() throws Exception {
        List<StatRow> list = new ArrayList<>();
        String sql = "SELECT c.id AS category_id, c.name AS category_name, " +
                     "COUNT(i.id) AS total_items, COALESCE(SUM(i.amount), 0) AS total_amount " +
                     "FROM category c LEFT JOIN item i ON c.id = i.category_id " +
                     "GROUP BY c.id, c.name " +
                     "ORDER BY total_amount DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StatRow row = new StatRow();
                row.setCategoryId(rs.getString("category_id"));
                row.setCategoryName(rs.getString("category_name"));
                row.setTotalItems(rs.getInt("total_items"));
                row.setTotalAmount(rs.getDouble("total_amount"));
                list.add(row);
            }
        }
        return list;
    }
}
