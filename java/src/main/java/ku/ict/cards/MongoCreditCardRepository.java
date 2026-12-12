package ku.ict.cards;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class MongoCreditCardRepository implements ICreditCardRepository {
    private final MongoClient client;
    private final MongoCollection<Document> collection;

    public MongoCreditCardRepository(String uri) {
        client = MongoClients.create(uri);
        collection = client.getDatabase("bankdb").getCollection("credit_cards");
        try {
            collection.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));
        } catch (RuntimeException e) {
            client.close();
            throw e;
        }
    }

    private Document toDocument(CreditCard card) {
        return new Document("id", card.getId())
                .append("holder_name", card.getHolderName())
                .append("last_four", card.getLastFour())
                .append("credit_limit", card.getCreditLimit())
                .append("status", card.getStatus());
    }

    private CreditCard readCard(Document doc) {
        return new CreditCard(doc.getInteger("id"), doc.getString("holder_name"),
                doc.getString("last_four"), doc.getInteger("credit_limit"), doc.getString("status"));
    }

    @Override
    public CreditCard save(CreditCard card) {
        collection.insertOne(toDocument(card));
        return card;
    }

    @Override
    public CreditCard findById(int id) {
        Document doc = collection.find(Filters.eq("id", id)).first();
        return doc == null ? null : readCard(doc);
    }

    @Override
    public List<CreditCard> findAll() {
        List<CreditCard> cards = new ArrayList<>();
        for (Document doc : collection.find().sort(Sorts.ascending("id"))) {
            cards.add(readCard(doc));
        }
        return cards;
    }

    @Override
    public boolean update(CreditCard card) {
        return collection.replaceOne(Filters.eq("id", card.getId()), toDocument(card)).getMatchedCount() > 0;
    }

    @Override
    public boolean deleteById(int id) {
        return collection.deleteOne(Filters.eq("id", id)).getDeletedCount() > 0;
    }

    @Override
    public void close() { client.close(); }
}
