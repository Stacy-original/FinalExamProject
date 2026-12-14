package src;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoRoleRepository implements RoleRepository {

    private final MongoCollection<Document> roles;
    private final MongoCollection<Document> counters;

    public MongoRoleRepository(String uri, String databaseName) {
        MongoDatabase db = MongoClients.create(uri).getDatabase(databaseName);
        this.roles = db.getCollection("roles");
        this.counters = db.getCollection("counters");
    }

    @Override
    public List<Role> findAll() {
        return roles.find().sort(Sorts.ascending("_id")).map(this::toRole).into(new ArrayList<>());
    }

    @Override
    public Optional<Role> findById(int id) {
        return Optional.ofNullable(roles.find(eq("_id", id)).first()).map(this::toRole);
    }

    @Override
    public Role create(Role role) {
        role.setId(nextId());
        roles.insertOne(toDocument(role));
        return role;
    }

    @Override
    public void update(Role role) {
        roles.replaceOne(eq("_id", role.getId()), toDocument(role));
    }

    @Override
    public void deleteById(int id) {
        roles.deleteOne(eq("_id", id));
    }

    // MongoDB has no SERIAL, so a "counters" document gives the next number
    private int nextId() {
        Document counter = counters.findOneAndUpdate(eq("_id", "role_id"), Updates.inc("seq", 1),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return counter.getInteger("seq");
    }

    private Document toDocument(Role r) {
        return new Document("_id", r.getId())
                .append("name", r.getName())
                .append("description", r.getDescription())
                .append("access_level", r.getAccessLevel())
                .append("can_manage_courses", r.isCanManageCourses());
    }

    private Role toRole(Document d) {
        return new Role(d.getInteger("_id"), d.getString("name"), d.getString("description"),
                d.getInteger("access_level"), d.getBoolean("can_manage_courses", false));
    }
}
