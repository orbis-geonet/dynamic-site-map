package to.orbis.dashboard.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import to.orbis.dashboard.models.constant.PostType;
import to.orbis.dashboard.models.constant.SiteMapType;
import to.orbis.dashboard.models.entity.Entity;
import to.orbis.dashboard.models.entity.Group;
import to.orbis.dashboard.models.entity.Place;
import to.orbis.dashboard.models.entity.Post;
import to.orbis.dashboard.models.entity.User;
import to.orbis.dashboard.repositories.GroupRepository;
import to.orbis.dashboard.repositories.PlaceRepository;
import to.orbis.dashboard.repositories.PostRepository;
import to.orbis.dashboard.repositories.UserRepository;

import java.util.List;

import static to.orbis.dashboard.models.constant.LinksTemplate.GROUPS_COMMON_LINK;
import static to.orbis.dashboard.models.constant.LinksTemplate.PLACES_COMMON_LINK;
import static to.orbis.dashboard.models.constant.LinksTemplate.POSTS_COMMON_LINK;
import static to.orbis.dashboard.models.constant.LinksTemplate.USERS_COMMON_LINK;

@Service
@RequiredArgsConstructor
public class SiteMapDataService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final PostRepository postRepository;

    public long getTotalCount(SiteMapType type) {
        return switch (type) {
            case GROUPS -> groupRepository.countAllForSiteMap();
            case PLACES -> placeRepository.countAllForSiteMap();
            case POSTS -> postRepository.countAllForSiteMap(List.of(PostType.CHECK_IN, PostType.EVENT));
            case USERS -> userRepository.countAllForSiteMap();
        };
    }

    public List<String> getLink(SiteMapType type, int page, int limit) {
        PageRequest pageRequest = PageRequest.of(page, limit);
        return switch (type) {
            case GROUPS -> fetchLinks(
                    groupRepository.findAllBySlugIsNotNullAndDeletedIsFalse(pageRequest),
                    GROUPS_COMMON_LINK
            );
            case PLACES -> fetchLinks(
                    placeRepository.findAllForSiteMap(pageRequest),
                    PLACES_COMMON_LINK
            );
            case POSTS -> fetchLinks(
                    postRepository.findAllForSiteMap(List.of(PostType.CHECK_IN, PostType.EVENT), pageRequest),
                    POSTS_COMMON_LINK
            );
            case USERS -> fetchLinks(
                    userRepository.findAllForSiteMap(pageRequest),
                    USERS_COMMON_LINK
            );
        };
    }

    private <T extends Entity> List<String> fetchLinks(
            List<T> pageData, String linkTemplate
    ) {
        return pageData.stream()
                .filter(entity -> !isDeleted(entity))
                .map(entity -> String.format(linkTemplate, extractSlug(entity)))
                .toList();
    }

    private boolean isDeleted(Entity entity) {
        return entity.isDeleted();
    }

    private String extractSlug(Object entity) {
        if (entity instanceof Group) {
            return ((Group) entity).getSlug();
        } else if (entity instanceof Place) {
            return ((Place) entity).getSlug();
        } else if (entity instanceof Post) {
            return ((Post) entity).getPostKey();
        } else if (entity instanceof User) {
            return ((User) entity).getSlug();
        } else {
            throw new IllegalArgumentException("Unsupported entity type: " + entity.getClass());
        }
    }

}
