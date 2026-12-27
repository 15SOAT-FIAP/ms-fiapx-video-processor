package br.com.fiapx.ms_fiapx_video_processor.domain;

import br.com.fiapx.ms_fiapx_video_processor.domain.exception.InvalidVideoKeyException;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record UploadedVideo(UUID id, String originalFileKey) {

    // Mesmo formato de chave que o ms-fiapx-video-api gera ao registrar o vídeo
    private static final Pattern ORIGINAL_FILE_KEY = Pattern.compile(
            "videos/([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})/original");

    public static UploadedVideo fromKey(String originalFileKey) {
        Matcher matcher = ORIGINAL_FILE_KEY.matcher(originalFileKey == null ? "" : originalFileKey);
        if (!matcher.matches()) {
            throw new InvalidVideoKeyException(originalFileKey);
        }
        return new UploadedVideo(UUID.fromString(matcher.group(1)), originalFileKey);
    }

    public String resultFileKey() {
        return "videos/" + id + "/frames.zip";
    }
}
