package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

public class FrameExtractionException extends RuntimeException {

    public FrameExtractionException(String message) {
        super(message);
    }

    public FrameExtractionException(String message, Throwable cause) {
        super(message, cause);
    }
}
