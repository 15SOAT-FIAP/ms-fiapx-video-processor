package br.com.fiapx.ms_fiapx_video_processor.config;

import br.com.fiapx.ms_fiapx_video_processor.adapters.gateways.S3VideoStorage;
import br.com.fiapx.ms_fiapx_video_processor.domain.VideoStorage;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

import java.net.URI;

@Configuration
@EnableConfigurationProperties(AwsProperties.class)
public class S3Config {

    @Bean(destroyMethod = "close")
    S3Client s3Client(AwsProperties properties) {
        S3ClientBuilder builder = S3Client.builder().region(Region.of(properties.region()));
        if (StringUtils.hasText(properties.endpoint())) {
            builder.endpointOverride(URI.create(properties.endpoint())).forcePathStyle(true);
        }
        return builder.build();
    }

    @Bean
    VideoStorage videoStorage(S3Client s3Client, AwsProperties properties) {
        return new S3VideoStorage(s3Client, properties.bucket());
    }
}
