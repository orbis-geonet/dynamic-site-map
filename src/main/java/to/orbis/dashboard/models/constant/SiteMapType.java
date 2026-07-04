package to.orbis.dashboard.models.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SiteMapType {
    GROUPS("groups"),
    PLACES("places"),
    POSTS("posts"),
    USERS("users"),;

    private final String partFileName;
}
