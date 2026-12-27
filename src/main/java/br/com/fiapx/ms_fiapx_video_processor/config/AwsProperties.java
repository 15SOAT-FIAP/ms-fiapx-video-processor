package br.com.fiapx.ms_fiapx_video_processor.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("processor.aws")
public record AwsProperties(
        @NotBlank String region,
        String endpoint,
        @NotBlank String bucket) {
}
