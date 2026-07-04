package to.orbis.dashboard.services;


import com.google.api.gax.paging.Page;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import to.orbis.dashboard.config.property.StorageConfiguration;
import to.orbis.dashboard.models.constant.SiteMapType;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class FireStorageService {
    private final StorageConfiguration configuration;
    private Storage storage;

    public final static String GOOGLE_FOLDER_NAME = "sitemap";

    @PostConstruct
    public void init() {
        String credentialPath = configuration.getCredentialPath();
        try (InputStream credentialsStream = openCredentials(credentialPath)) {
            storage = StorageOptions.newBuilder()
                    .setCredentials(ServiceAccountCredentials.fromStream(credentialsStream))
                    .setProjectId(configuration.getProjectId())
                    .build()
                    .getService();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load GCP credentials", e);
        }
    }

    /**
     * Resolves the service-account key from an external filesystem path first
     * (the secret is provided at deploy time via GOOGLE_CREDENTIALS_PATH and is
     * never committed), falling back to a classpath resource for compatibility.
     */
    private InputStream openCredentials(String credentialPath) throws IOException {
        File file = new File(credentialPath);
        if (file.isFile()) {
            return new FileInputStream(file);
        }
        InputStream classpathStream = this.getClass().getResourceAsStream(credentialPath);
        if (classpathStream != null) {
            return classpathStream;
        }
        throw new RuntimeException("GCP credential file not found at: " + credentialPath
                + " (set the GOOGLE_CREDENTIALS_PATH env var to the service-account key)");
    }

    public int deleteAllFilesInFolder(SiteMapType type) {
        String folderPrefix = GOOGLE_FOLDER_NAME + "/";
        Bucket bucket = storage.get(configuration.getBucketName());
        Page<Blob> blobs = bucket.list(Storage.BlobListOption.prefix(folderPrefix));

        int deleted = 0;
        for (Blob blob : blobs.iterateAll()) {
            if (blob.getName().contains(type.getPartFileName())) {
                storage.delete(blob.getBlobId());
                deleted++;
            }
        }

        return deleted;
    }

    public WriteChannel createWriteChanel(
            String fileName, String contentType
    ) {
        String fullFileName = String.format("%s/%s", GOOGLE_FOLDER_NAME, fileName);
        var blobId = BlobId.of(configuration.getBucketName(), fullFileName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(contentType).build();
        return storage.writer(blobInfo);
    }
}
