package to.orbis.dashboard.models.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Builder
@Getter
public class PageResponse {
    private List<String> links;
    private int pageNumber;
    private int allPages;
    private long allEntities;
}
