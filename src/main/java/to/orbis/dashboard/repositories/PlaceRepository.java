package to.orbis.dashboard.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import to.orbis.dashboard.models.entity.Place;

import java.util.List;

@Repository
public interface PlaceRepository extends MongoRepository<Place, ObjectId> {

    @Query("{'slug': { '$ne': null }, '$or': [ { 'deleted': false }, { 'deleted': null } ] }")
    List<Place> findAllForSiteMap(PageRequest pageRequest);

    @Aggregation(pipeline = {
            "{ $match: { 'slug': { '$ne': null }, '$or': [ { 'deleted': false }, { 'deleted': null } ] } }",
            "{ $count: 'total' }"
    })
    long countAllForSiteMap();
}
