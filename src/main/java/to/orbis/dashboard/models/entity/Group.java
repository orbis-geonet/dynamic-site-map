package to.orbis.dashboard.models.entity;

import lombok.*;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "groups")
@FieldNameConstants(asEnum = true)
@ToString
@NoArgsConstructor
public class Group extends Entity {

    String groupKey;
    String slug;
    String emptySlug;
}
