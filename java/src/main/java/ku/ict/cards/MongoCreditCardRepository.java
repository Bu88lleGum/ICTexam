package ku.ict.cards;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class MongoCreditCardRepository implements ICreditCardRepository {
    private final MongoClient client;
    private final MongoCollection<Document> collection;
    private final MongoCollection<Document> counters;

    public MongoCreditCardRepository(String uri) {
        client = MongoClients.create(uri);
        collection = client.getDatabase("bankdb").getCollection("credit_cards");
        counters = client.getDatabase("bankdb").getCollection("counters");
        try {
            collection.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));
            Document last = collection.find().sort(Sorts.descending("id")).first();
            int maxId = last == null ? 0 : last.getInteger("id");
            // The counter never decreases, even if the highest card is deleted.
            counters.updateOne(Filters.eq("_id", "credit_cards"), Updates.max("value", maxId),
                    new UpdateOptions().upsert(true));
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
        if (card.getId() != 0) throw new IllegalArgumentException("New card must not have an ID");
        // Atomic increment: two concurrent inserts cannot receive the same ID.
        Document counter = counters.findOneAndUpdate(
                Filters.and(Filters.eq("_id", "credit_cards"), Filters.lt("value", Integer.MAX_VALUE)),
                Updates.inc("value", 1), new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
        if (counter == null) throw new IllegalStateException("No more card IDs available");
        CreditCard saved = new CreditCard(counter.getInteger("value"), card.getHolderName(),
                card.getLastFour(), card.getCreditLimit(), card.getStatus());
        collection.insertOne(toDocument(saved));
        return saved;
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
        if (card.getId() <= 0) throw new IllegalArgumentException("ID must be positive");
        return collection.replaceOne(Filters.eq("id", card.getId()), toDocument(card)).getMatchedCount() > 0;
    }

    @Override
    public boolean deleteById(int id) {
        return collection.deleteOne(Filters.eq("id", id)).getDeletedCount() > 0;
    }

    @Override
    public void close() { client.close(); }
}
