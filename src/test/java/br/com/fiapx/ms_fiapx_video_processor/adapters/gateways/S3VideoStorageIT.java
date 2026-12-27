package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
class S3VideoStorageIT {

    private static final String BUCKET = "fiapx-videos";

    @Container
    private static final LocalStackContainer LOCALSTACK =
            new LocalStackContainer(DockerImageName.parse("localstack/localstack:4.13.1")).withServices("s3");

    private static S3Client s3Client;
    private static S3VideoStorage storage;

    @TempDir
    Path tempDir;

    @BeforeAll
    static void createBucket() {
        s3Client = S3Client.builder()
                .endpointOverride(LOCALSTACK.getEndpoint())
                .forcePathStyle(true)
                .region(Region.of(LOCALSTACK.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(LOCALSTACK.getAccessKey(), LOCALSTACK.getSecretKey())))
                .build();
        s3Client.createBucket(request -> request.bucket(BUCKET));
        storage = new S3VideoStorage(s3Client, BUCKET);
    }

    @AfterAll
    static void closeClient() {
        s3Client.close();
    }

    @Test
    void shouldDownloadWhatWasUploadedIntoFixedFileName() throws IOException {
        String key = "uploads/user-1/" + UUID.randomUUID() + "/meu vídeo.mp4";
        Path source = Files.writeString(tempDir.resolve("source.mp4"), "conteúdo do vídeo");
        Path downloadDir = Files.createDirectory(tempDir.resolve("download"));

        storage.upload(source, key);
        Path downloaded = storage.download(key, downloadDir);

        assertThat(downloaded).isEqualTo(downloadDir.resolve("video"));
        assertThat(downloaded).hasSameTextualContentAs(source);
    }

    @Test
    void shouldFailWithObjectLocationWhenKeyDoesNotExist() {
        String key = "videos/" + UUID.randomUUID() + "/original";

        assertThatThrownBy(() -> storage.download(key, tempDir))
                .isInstanceOf(VideoStorageException.class)
                .hasMessageStartingWith("Não foi possível baixar s3://" + BUCKET + "/" + key);
    }

    @Test
    void shouldFailWithObjectLocationWhenBucketDoesNotExist() throws IOException {
        S3VideoStorage missingBucket = new S3VideoStorage(s3Client, "bucket-inexistente");
        Path zip = Files.writeString(tempDir.resolve("frames.zip"), "zip");

        assertThatThrownBy(() -> missingBucket.upload(zip, "videos/1/frames.zip"))
                .isInstanceOf(VideoStorageException.class)
                .hasMessageStartingWith("Não foi possível enviar s3://bucket-inexistente/videos/1/frames.zip");
    }
}
