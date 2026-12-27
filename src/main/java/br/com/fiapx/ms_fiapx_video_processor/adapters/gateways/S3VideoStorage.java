package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_processor.domain.VideoStorage;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;

import java.nio.file.Path;

@RequiredArgsConstructor
public class S3VideoStorage implements VideoStorage {

    private static final String DOWNLOADED_FILE_NAME = "video";

    private final S3Client s3Client;
    private final String bucket;

    @Override
    public Path download(String key, Path targetDirectory) {
        Path target = targetDirectory.resolve(DOWNLOADED_FILE_NAME);
        try {
            s3Client.getObject(request -> request.bucket(bucket).key(key), ResponseTransformer.toFile(target));
            return target;
        } catch (SdkException e) {
            throw new VideoStorageException("Não foi possível baixar " + location(key) + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void upload(Path file, String key) {
        try {
            s3Client.putObject(request -> request.bucket(bucket).key(key), RequestBody.fromFile(file));
        } catch (SdkException e) {
            throw new VideoStorageException("Não foi possível enviar " + location(key) + ": " + e.getMessage(), e);
        }
    }

    private String location(String key) {
        return "s3://" + bucket + "/" + key;
    }
}
