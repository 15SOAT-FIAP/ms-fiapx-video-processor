package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Roda o ffmpeg de verdade: precisa do binário no PATH ou em FFMPEG_PATH
class FfmpegFrameExtractorIT {

    private static final String FFMPEG = Objects.requireNonNullElse(System.getenv("FFMPEG_PATH"), "ffmpeg");
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    @TempDir
    static Path sharedDir;

    private static Path threeSecondVideo;

    @TempDir
    Path outputDir;

    @BeforeAll
    static void generateThreeSecondVideo() throws IOException, InterruptedException {
        threeSecondVideo = sharedDir.resolve("video.mp4");
        Process process = new ProcessBuilder(FFMPEG, "-hide_banner", "-loglevel", "error",
                "-f", "lavfi", "-i", "testsrc=duration=3:size=160x120:rate=10",
                "-pix_fmt", "yuv420p", "-y", threeSecondVideo.toString())
                .inheritIO()
                .start();
        assertThat(process.waitFor()).as("geração do vídeo de teste").isZero();
    }

    @Test
    void shouldExtractOneFramePerSecondInOrder() {
        FfmpegFrameExtractor extractor = new FfmpegFrameExtractor(FFMPEG, 1, TIMEOUT);

        List<Path> frames = extractor.extract(threeSecondVideo, outputDir.resolve("frames"));

        assertThat(frames).extracting(frame -> frame.getFileName().toString())
                .containsExactly("frame_000001.png", "frame_000002.png", "frame_000003.png");
        assertThat(frames).allSatisfy(frame -> assertThat(Files.size(frame)).isPositive());
    }

    @Test
    void shouldFollowConfiguredFramesPerSecond() {
        FfmpegFrameExtractor extractor = new FfmpegFrameExtractor(FFMPEG, 2, TIMEOUT);

        List<Path> frames = extractor.extract(threeSecondVideo, outputDir.resolve("frames"));

        assertThat(frames).hasSize(6);
    }

    @Test
    void shouldFailWithFfmpegOutputWhenFileIsNotAVideo() throws IOException {
        Path notAVideo = Files.writeString(outputDir.resolve("video.mp4"), "isto não é um vídeo");
        FfmpegFrameExtractor extractor = new FfmpegFrameExtractor(FFMPEG, 1, TIMEOUT);

        assertThatThrownBy(() -> extractor.extract(notAVideo, outputDir.resolve("frames")))
                .isInstanceOf(FrameExtractionException.class)
                .hasMessageStartingWith("O ffmpeg saiu com código");
    }

    @Test
    void shouldStopFfmpegWhenTimeoutIsExceeded() {
        FfmpegFrameExtractor extractor = new FfmpegFrameExtractor(FFMPEG, 1, Duration.ofMillis(1));

        assertThatThrownBy(() -> extractor.extract(threeSecondVideo, outputDir.resolve("frames")))
                .isInstanceOf(FrameExtractionException.class)
                .hasMessageContaining("não terminou dentro do limite");
    }

    @Test
    void shouldFailWhenFfmpegIsNotInstalled() {
        FfmpegFrameExtractor extractor = new FfmpegFrameExtractor("ffmpeg-inexistente", 1, TIMEOUT);

        assertThatThrownBy(() -> extractor.extract(threeSecondVideo, outputDir.resolve("frames")))
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("Não foi possível extrair os frames");
    }
}
