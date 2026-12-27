package br.com.fiapx.ms_fiapx_video_processor.domain;

import java.nio.file.Path;
import java.util.List;

public interface FrameExtractor {

    List<Path> extract(Path videoFile, Path outputDirectory);
}
