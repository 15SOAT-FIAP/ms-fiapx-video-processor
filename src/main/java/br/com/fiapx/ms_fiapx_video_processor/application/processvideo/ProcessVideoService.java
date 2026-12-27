package br.com.fiapx.ms_fiapx_video_processor.application.processvideo;

import br.com.fiapx.ms_fiapx_video_processor.domain.FrameExtractor;
import br.com.fiapx.ms_fiapx_video_processor.domain.FramePackager;
import br.com.fiapx.ms_fiapx_video_processor.domain.ProcessingStatusPublisher;
import br.com.fiapx.ms_fiapx_video_processor.domain.UploadedVideo;
import br.com.fiapx.ms_fiapx_video_processor.domain.VideoStorage;
import br.com.fiapx.ms_fiapx_video_processor.domain.exception.NoFramesExtractedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@RequiredArgsConstructor
public class ProcessVideoService implements ProcessVideoUseCase {

    private final VideoStorage videoStorage;
    private final FrameExtractor frameExtractor;
    private final FramePackager framePackager;
    private final ProcessingStatusPublisher statusPublisher;

    @Override
    public void execute(String originalFileKey) {
        UploadedVideo video = UploadedVideo.fromKey(originalFileKey);
        statusPublisher.processing(video.id());

        try {
            process(video);
        } catch (Exception e) {
            log.error("Falha ao processar o vídeo {}", video.id(), e);
            statusPublisher.failed(video.id(), e.toString());
            return;
        }

        // Fora do try: se a publicação falhar, a exceção sobe e a mensagem volta para a fila
        statusPublisher.completed(video.id(), video.resultFileKey());
    }

    private void process(UploadedVideo video) throws IOException {
        Path workDirectory = Files.createTempDirectory("video-" + video.id());
        try {
            Path videoFile = videoStorage.download(video.originalFileKey(), workDirectory);
            List<Path> frames = frameExtractor.extract(videoFile, workDirectory.resolve("frames"));
            if (frames.isEmpty()) {
                throw new NoFramesExtractedException(video.id());
            }
            Path zipFile = framePackager.pack(frames, workDirectory.resolve("frames.zip"));
            videoStorage.upload(zipFile, video.resultFileKey());
        } finally {
            deleteRecursively(workDirectory);
        }
    }

    private static void deleteRecursively(Path directory) {
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        } catch (IOException e) {
            log.warn("Não foi possível apagar a pasta temporária {}", directory, e);
        }
    }
}
