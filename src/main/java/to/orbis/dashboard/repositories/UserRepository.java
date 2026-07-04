package to.orbis.dashboard.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import to.orbis.dashboard.models.entity.User;

import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, ObjectId> {

    @Query("{ 'slug': { '$ne': null }, '$or': [ { 'deleted': false }, { 'deleted': null } ] }")
    List<User> findAllForSiteMap(Pageable pageable);

    @Aggregation(pipeline = {
            "{ $match: { 'slug': { '$ne': null }, '$or': [ { 'deleted': false }, { 'deleted': null } ] } }",
            "{ $count: 'total' }"
    })
    long countAllForSiteMap();
}
