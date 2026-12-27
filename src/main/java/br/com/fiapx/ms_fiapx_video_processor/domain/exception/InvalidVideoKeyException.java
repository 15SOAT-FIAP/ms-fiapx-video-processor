package br.com.fiapx.ms_fiapx_video_processor.domain.exception;

public class InvalidVideoKeyException extends RuntimeException {

    public InvalidVideoKeyException(String originalFileKey) {
        super("Chave de vídeo inválida: " + originalFileKey);
    }
}
