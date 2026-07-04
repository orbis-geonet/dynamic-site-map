package to.orbis.dashboard.job;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import to.orbis.dashboard.models.constant.SiteMapType;
import to.orbis.dashboard.services.SiteMapService;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "job-enabled", havingValue = "true")
public class SiteMapJob {
    private final SiteMapService siteMapService;

    @Scheduled(fixedDelayString = "${app.job-delay-min}", timeUnit = TimeUnit.MINUTES)
    public void runJob() {
//        Arrays.stream(SiteMapType.values())
//                .forEach(siteMapService::createSiteMap);
        siteMapService.createSiteMap(SiteMapType.PLACES);
    }
}
