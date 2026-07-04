package to.orbis.dashboard.services;

import com.google.cloud.WriteChannel;
import com.redfin.sitemapgenerator.WebSitemapGenerator;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.LocalDate;
import org.springframework.stereotype.Service;
import to.orbis.dashboard.config.property.AppConfiguration;
import to.orbis.dashboard.models.constant.LinksTemplate;
import to.orbis.dashboard.models.constant.SiteMapType;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static to.orbis.dashboard.models.constant.LinksTemplate.FIRST_LINK_PART;

@Slf4j
@Service
@RequiredArgsConstructor
public class SiteMapService {

    private final FireStorageService fireStorageService;
    private final SiteMapDataService siteMapDataService;

    private final AppConfiguration appConfiguration;

    private final static String FILE_FOLDER = "site-maps";
    private final static String CONTENT_TYPE = "application/xml";
    private final static String SITEMAP_DEFAULT_FILE_NAME = "sitemap.xml";

    private final static Map<SiteMapType, LocalDate> TYPES_MEMORY = new ConcurrentHashMap<>();


    @SneakyThrows
    public void createSiteMap(SiteMapType type) {
        LocalDate newRunTime = TYPES_MEMORY.get(type);
        if (newRunTime == null || newRunTime.isBefore(LocalDate.now())) {
            log.info("Sitemap {} should be created NOW", type);
            TYPES_MEMORY.remove(type);

            int deleted = fireStorageService.deleteAllFilesInFolder(type);
            log.info("createSiteMap: type: {} deleted {} files", type, deleted);

            int maxNumber = LinksTemplate.getMaxEntities(type, appConfiguration.getMaxRowPerFile());
            long total = siteMapDataService.getTotalCount(type);
            int totalPages = (int) Math.ceil((double) total / maxNumber);

            log.info("createSiteMap: type={}, totalPages={}, totalEntities={}", type, totalPages, total);

            Path directoryPath = Files.createTempDirectory(FILE_FOLDER);
            File directory = directoryPath.toFile();
            if (!directory.exists() && !directory.mkdirs()) {
                log.error("Failed to create directory: {}", FILE_FOLDER);
                return;
            }

            createFiles(type, directory, maxNumber, totalPages);
            log.info("Sitemap generation completed for type {}", type);
        } else {
            log.info("Sitemap {} should be created at {}", type, newRunTime);
        }
    }

    private void createFiles(
            SiteMapType type,
            File directory,
            int maxNumber,
            int totalPages
    ) {
        int pagesInner = maxNumber / appConfiguration.getMaxRowPerRequest();
        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        // Queue to store exceptions from threads
        Queue<Exception> errorQueue = new ConcurrentLinkedQueue<>();

        int fileNumber = 0;
        int pageInnerStart = 0;
        int pageInnerEnd = pagesInner;

        while (fileNumber < totalPages) {
            final int currentFileNumber = fileNumber;
            final int currentPageInnerStart = pageInnerStart;
            final int currentPageInnerEnd = pageInnerEnd;

            executorService.execute(() -> {
                try {
                    createSiteMapFileWithRepeat(0, type, directory, currentFileNumber, currentPageInnerStart, currentPageInnerEnd);
                } catch (Exception e) {
                    log.error("Error:", e);
                    errorQueue.add(e);
                }
            });

            pageInnerStart = pageInnerStart + pagesInner + 1;
            pageInnerEnd = pageInnerEnd + pagesInner + 1;
            fileNumber++;
        }

        executorService.shutdown();

        try {
            // Wait until all tasks finish or timeout occurs
            if (!executorService.awaitTermination(10, TimeUnit.MINUTES)) {
                log.error("Timeout reached before all tasks completed. Forcing shutdown...");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
            log.error("Thread was interrupted while waiting for termination", e);
        }

        // Add to map only if no errors occurred
        if (errorQueue.isEmpty()) {
            TYPES_MEMORY.put(type, LocalDate.now().plusDays(appConfiguration.getCreateSiteMapDelayDays()));
            log.info("Successfully created all files. Updated TYPES_MEMORY for {}", type);
        } else {
            log.error("Some tasks failed. Not updating TYPES_MEMORY.");
        }
    }

    private void createSiteMapFileWithRepeat(
            int repeatNumber,
            SiteMapType type,
            File directory,
            int fileNumber,
            int pageInnerStart,
            int pageInnerEnd
    ) throws IOException {
        try {
            createSiteMapFile(type, directory, fileNumber, pageInnerStart, pageInnerEnd);
        } catch (Exception e) {
            if (repeatNumber < 5) {
                repeatNumber++;
                createSiteMapFileWithRepeat(
                        repeatNumber, type, directory, fileNumber, pageInnerStart, pageInnerEnd);
            } else {
                throw e;
            }
        }
    }

    private void createSiteMapFile(
            SiteMapType type,
            File directory,
            int fileNumber,
            int pageInnerStart,
            int pageInnerEnd
    ) throws IOException {
        WebSitemapGenerator wsg = new WebSitemapGenerator(FIRST_LINK_PART, directory);
        AtomicInteger lineNumber = new AtomicInteger(1);

        int pageInner = pageInnerStart;

        List<String> links = siteMapDataService.getLink(type, pageInner, appConfiguration.getMaxRowPerRequest());

        if (!links.isEmpty()) {
            while (!links.isEmpty() && pageInnerEnd != pageInner) {
                links.forEach(it -> {
                    lineNumber.getAndIncrement();
                    wsg.addUrl(it);
                });

                log.info("createSiteMapFile: type: {} Line pages {} added", type, pageInner);
                pageInner++;
                links = siteMapDataService.getLink(type, pageInner, appConfiguration.getMaxRowPerRequest());
            }

            wsg.write();

            Path siteMapPath = directory.toPath().resolve(SITEMAP_DEFAULT_FILE_NAME);

            // Rename and move the file
            String fileName = getFileName(type, fileNumber);
            Path renamedFilePath = directory.toPath().resolve(fileName);
            Files.move(siteMapPath, renamedFilePath);

            Files.deleteIfExists(siteMapPath);

            // Upload to storage
            WriteChannel channel = fireStorageService.createWriteChanel(
                    fileName, CONTENT_TYPE
            );
            channel.write(ByteBuffer.wrap(Files.readAllBytes(renamedFilePath)));
            channel.close();

            log.info("createSiteMapFile: type: {}. Sitemap file {} created successfully: {}", type, fileNumber, renamedFilePath);
        }
    }

    private String getFileName(SiteMapType type, int page) {
        return type.getPartFileName() + "-" + page + "-sitemap.xml";
    }
}
