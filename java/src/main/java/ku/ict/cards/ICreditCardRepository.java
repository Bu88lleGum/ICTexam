package ku.ict.cards;

import java.util.List;

public interface ICreditCardRepository extends AutoCloseable {
    CreditCard save(CreditCard card) throws Exception;
    CreditCard findById(int id) throws Exception;
    List<CreditCard> findAll() throws Exception;
    boolean update(CreditCard card) throws Exception;
    boolean deleteById(int id) throws Exception;
    @Override
    void close() throws Exception;
}
