package to.orbis.dashboard.models.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.mongodb.core.mapping.Document;
import to.orbis.dashboard.models.constant.PostType;

@EqualsAndHashCode(callSuper = true)
@Data
@Document(collection = "posts")
@FieldNameConstants(asEnum = true)
public class Post extends Entity {
    String postKey;
    PostType type;
    String shareLink;
    String fullShareLink;
}
