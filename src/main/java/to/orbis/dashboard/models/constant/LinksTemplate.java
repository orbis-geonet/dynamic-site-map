package to.orbis.dashboard.models.constant;

import java.util.List;

public class LinksTemplate {
    public static int getMaxEntities(SiteMapType type, int mapRowPerFile) {
        return switch (type) {
            case GROUPS -> mapRowPerFile / GROUPS_LINKS_LIST.size();
            case PLACES -> mapRowPerFile / PLACES_LINKS_LIST.size();
            case POSTS -> mapRowPerFile / POSTS_LINKS_LIST.size();
            case USERS -> mapRowPerFile / USERS_LINKS_LIST.size();
        };
    }

    public final static String FIRST_LINK_PART = "https://orbis.social";

    public final static String GROUPS_COMMON_LINK = FIRST_LINK_PART + "/group/%s";
    public final static List<String> GROUPS_LINKS_LIST = List.of(
            GROUPS_COMMON_LINK
//            GROUPS_COMMON_LINK + "/events",
//            GROUPS_COMMON_LINK + "/places",
//            GROUPS_COMMON_LINK + "/members"
    );

    public final static String PLACES_COMMON_LINK = FIRST_LINK_PART + "/place/%s";
    public final static List<String> PLACES_LINKS_LIST = List.of(
            PLACES_COMMON_LINK
//            PLACES_COMMON_LINK + "/events"
    );

    public final static String POSTS_COMMON_LINK =  FIRST_LINK_PART + "/post/%s";
    public final static List<String> POSTS_LINKS_LIST  = List.of(
            POSTS_COMMON_LINK
    );

    public final static String USERS_COMMON_LINK = FIRST_LINK_PART + "/user/%s";
    public final static List<String> USERS_LINKS_LIST = List.of(
            USERS_COMMON_LINK
//            USERS_COMMON_LINK + "/feed",
//            USERS_COMMON_LINK + "/groups",
//            USERS_COMMON_LINK + "/followers",
//            USERS_COMMON_LINK + "/followings"
    );
}
