package ku.ict.cards;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostgresCreditCardRepository implements ICreditCardRepository {
    private final Connection connection;

    public PostgresCreditCardRepository(String url, String user, String password) throws SQLException {
        connection = DriverManager.getConnection(url, user, password);
    }

    private CreditCard readCard(ResultSet rs) throws SQLException {
        return new CreditCard(rs.getInt("id"), rs.getString("holder_name"),
                rs.getString("last_four"), rs.getInt("credit_limit"), rs.getString("status"));
    }

    @Override
    public CreditCard save(CreditCard card) throws SQLException {
        if (card.getId() != 0) throw new IllegalArgumentException("New card must not have an ID");
        String sql = "INSERT INTO credit_cards (holder_name, last_four, credit_limit, status) VALUES (?, ?, ?, ?) RETURNING *";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, card.getHolderName());
            stmt.setString(2, card.getLastFour());
            stmt.setInt(3, card.getCreditLimit());
            stmt.setString(4, card.getStatus());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new SQLException("No card returned after insert");
                return readCard(rs);
            }
        }
    }

    @Override
    public CreditCard findById(int id) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM credit_cards WHERE id = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? readCard(rs) : null;
            }
        }
    }

    @Override
    public List<CreditCard> findAll() throws SQLException {
        List<CreditCard> cards = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM credit_cards ORDER BY id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) cards.add(readCard(rs));
        }
        return cards;
    }

    @Override
    public boolean update(CreditCard card) throws SQLException {
        if (card.getId() <= 0) throw new IllegalArgumentException("ID must be positive");
        String sql = "UPDATE credit_cards SET holder_name=?, last_four=?, credit_limit=?, status=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, card.getHolderName());
            stmt.setString(2, card.getLastFour());
            stmt.setInt(3, card.getCreditLimit());
            stmt.setString(4, card.getStatus());
            stmt.setInt(5, card.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM credit_cards WHERE id=?")) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public void close() throws SQLException { connection.close(); }
}
