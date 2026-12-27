package br.com.fiapx.ms_fiapx_video_processor.domain.exception;

import java.util.UUID;

public class NoFramesExtractedException extends RuntimeException {

    public NoFramesExtractedException(UUID videoId) {
        super("Nenhum frame foi extraído do vídeo " + videoId);
    }
}
