package to.orbis.dashboard.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import to.orbis.dashboard.models.constant.PostType;
import to.orbis.dashboard.models.entity.Post;

import java.util.List;

@Repository
public interface PostRepository extends MongoRepository<Post, ObjectId> {

    @Query("{ 'type': { '$nin': ?0 }, '$or': [ { 'deleted': false }, { 'deleted': null } ] }")
    List<Post> findAllForSiteMap(List<PostType> types, PageRequest pageRequest);

    @Aggregation(pipeline = {
            "{ $match: { 'type': { '$nin': ?0 }, '$or': [ { 'deleted': false }, { 'deleted': null } ] } }",
            "{ $count: 'total' }"
    })
    long countAllForSiteMap(List<PostType> types);
}
