package to.orbis.dashboard.models.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.mongodb.core.mapping.Document;

@EqualsAndHashCode(callSuper = true)
@Data
@Document(collection = "places")
@FieldNameConstants(asEnum = true)
public class Place extends Entity {
    String name;

    String dominantGroupKey;

    String slug;
    String emptySlug;
}
