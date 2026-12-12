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
        String sql = "INSERT INTO credit_cards (id, holder_name, last_four, credit_limit, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, card.getId());
            stmt.setString(2, card.getHolderName());
            stmt.setString(3, card.getLastFour());
            stmt.setInt(4, card.getCreditLimit());
            stmt.setString(5, card.getStatus());
            stmt.executeUpdate();
            return card;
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
