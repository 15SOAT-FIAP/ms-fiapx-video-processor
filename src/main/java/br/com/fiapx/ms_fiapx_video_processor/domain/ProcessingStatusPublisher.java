package br.com.fiapx.ms_fiapx_video_processor.domain;

import java.util.UUID;

public interface ProcessingStatusPublisher {

    void processing(UUID videoId);

    void completed(UUID videoId, String resultFileKey);

    void failed(UUID videoId, String errorDetail);
}
