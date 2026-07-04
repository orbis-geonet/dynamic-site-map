package to.orbis.dashboard.config.property;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;

@Getter
@Setter
@ConstructorBinding
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "app")
public class AppConfiguration {
    private Boolean jobEnabled;
    private int jobDelayMin;
    private int maxRowPerFile;
    private int maxRowPerRequest;
    private int createSiteMapDelayDays;
}
