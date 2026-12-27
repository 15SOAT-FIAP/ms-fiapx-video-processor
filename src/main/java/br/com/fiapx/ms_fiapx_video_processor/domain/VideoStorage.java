package br.com.fiapx.ms_fiapx_video_processor.domain;

import java.nio.file.Path;

public interface VideoStorage {

    Path download(String key, Path targetDirectory);

    void upload(Path file, String key);
}
