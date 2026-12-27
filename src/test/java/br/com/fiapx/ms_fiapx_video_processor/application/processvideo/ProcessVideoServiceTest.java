package br.com.fiapx.ms_fiapx_video_processor.application.processvideo;

import br.com.fiapx.ms_fiapx_video_processor.domain.FrameExtractor;
import br.com.fiapx.ms_fiapx_video_processor.domain.FramePackager;
import br.com.fiapx.ms_fiapx_video_processor.domain.ProcessingStatusPublisher;
import br.com.fiapx.ms_fiapx_video_processor.domain.VideoStorage;
import br.com.fiapx.ms_fiapx_video_processor.domain.exception.InvalidVideoKeyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessVideoServiceTest {

    private static final UUID VIDEO_ID = UUID.fromString("3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90");
    private static final String ORIGINAL_FILE_KEY = "videos/" + VIDEO_ID + "/original";
    private static final String RESULT_FILE_KEY = "videos/" + VIDEO_ID + "/frames.zip";

    @Mock
    private VideoStorage videoStorage;
    @Mock
    private FrameExtractor frameExtractor;
    @Mock
    private FramePackager framePackager;
    @Mock
    private ProcessingStatusPublisher statusPublisher;

    @InjectMocks
    private ProcessVideoService service;

    private final ArgumentCaptor<Path> workDirectory = ArgumentCaptor.forClass(Path.class);

    @Test
    void shouldUploadZipAndPublishCompletedWhenProcessingSucceeds() {
        List<Path> frames = List.of(Path.of("frame_0001.png"), Path.of("frame_0002.png"));
        Path zipFile = Path.of("frames.zip");
        downloadVideoIntoWorkDirectory();
        when(frameExtractor.extract(any(), any())).thenReturn(frames);
        when(framePackager.pack(eq(frames), any())).thenReturn(zipFile);

        service.execute(ORIGINAL_FILE_KEY);

        InOrder order = inOrder(statusPublisher, videoStorage);
        order.verify(statusPublisher).processing(VIDEO_ID);
        order.verify(videoStorage).upload(zipFile, RESULT_FILE_KEY);
        order.verify(statusPublisher).completed(VIDEO_ID, RESULT_FILE_KEY);
        verify(statusPublisher, never()).failed(any(), anyString());
        assertThat(workDirectory.getValue()).doesNotExist();
    }

    @Test
    void shouldPublishFailedWhenNoFrameIsExtracted() {
        downloadVideoIntoWorkDirectory();
        when(frameExtractor.extract(any(), any())).thenReturn(List.of());

        service.execute(ORIGINAL_FILE_KEY);

        verify(statusPublisher).failed(eq(VIDEO_ID), contains("Nenhum frame foi extraído"));
        verify(videoStorage, never()).upload(any(), anyString());
        verify(statusPublisher, never()).completed(any(), anyString());
        assertThat(workDirectory.getValue()).doesNotExist();
    }

    @Test
    void shouldPublishFailedWhenExtractionThrows() {
        downloadVideoIntoWorkDirectory();
        when(frameExtractor.extract(any(), any())).thenThrow(new IllegalStateException("ffmpeg saiu com código 1"));

        service.execute(ORIGINAL_FILE_KEY);

        verify(statusPublisher).failed(eq(VIDEO_ID), contains("ffmpeg saiu com código 1"));
        verify(statusPublisher, never()).completed(any(), anyString());
        assertThat(workDirectory.getValue()).doesNotExist();
    }

    @Test
    void shouldPropagateWhenCompletedCannotBePublished() {
        downloadVideoIntoWorkDirectory();
        when(frameExtractor.extract(any(), any())).thenReturn(List.of(Path.of("frame_0001.png")));
        when(framePackager.pack(any(), any())).thenReturn(Path.of("frames.zip"));
        doThrow(new IllegalStateException("fila indisponível"))
                .when(statusPublisher).completed(VIDEO_ID, RESULT_FILE_KEY);

        assertThatThrownBy(() -> service.execute(ORIGINAL_FILE_KEY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("fila indisponível");
        verify(statusPublisher, never()).failed(any(), anyString());
    }

    @Test
    void shouldRejectInvalidKeyWithoutPublishingStatus() {
        assertThatThrownBy(() -> service.execute("chave-invalida"))
                .isInstanceOf(InvalidVideoKeyException.class);

        verifyNoInteractions(videoStorage, statusPublisher);
    }

    // Cria um arquivo na pasta de trabalho para o teste conferir que ela é apagada no final
    private void downloadVideoIntoWorkDirectory() {
        when(videoStorage.download(eq(ORIGINAL_FILE_KEY), workDirectory.capture()))
                .thenAnswer(invocation -> Files.createFile(invocation.<Path>getArgument(1).resolve("video.mp4")));
    }
}
