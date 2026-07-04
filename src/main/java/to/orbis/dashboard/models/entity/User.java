package to.orbis.dashboard.models.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.mongodb.core.mapping.Document;


@EqualsAndHashCode(callSuper = true)
@Data
@Document(collection = "users")
@FieldNameConstants(asEnum = true)
@RequiredArgsConstructor
public class User extends Entity {

    String email;
    String displayName;

    String slug;
    String emptySlug;
}

