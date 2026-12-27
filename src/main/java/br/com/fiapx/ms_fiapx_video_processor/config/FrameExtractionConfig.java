package br.com.fiapx.ms_fiapx_video_processor.config;

import br.com.fiapx.ms_fiapx_video_processor.adapters.gateways.FfmpegFrameExtractor;
import br.com.fiapx.ms_fiapx_video_processor.domain.FrameExtractor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FfmpegProperties.class)
public class FrameExtractionConfig {

    @Bean
    FrameExtractor frameExtractor(FfmpegProperties properties) {
        return new FfmpegFrameExtractor(properties.path(), properties.framesPerSecond(), properties.timeout());
    }
}
