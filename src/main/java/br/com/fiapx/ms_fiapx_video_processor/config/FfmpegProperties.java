package br.com.fiapx.ms_fiapx_video_processor.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("processor.ffmpeg")
public record FfmpegProperties(
        @NotBlank String path,
        @Positive int framesPerSecond,
        @NotNull Duration timeout) {
}
