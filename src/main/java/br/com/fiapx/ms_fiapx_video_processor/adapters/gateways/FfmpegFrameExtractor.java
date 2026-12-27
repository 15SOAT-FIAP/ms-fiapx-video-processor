package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_processor.domain.FrameExtractor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public class FfmpegFrameExtractor implements FrameExtractor {

    // Seis dígitos mantêm a ordem alfabética igual à ordem dos frames em vídeos longos
    private static final String FRAME_PATTERN = "frame_%06d.png";
    private static final String FRAME_FILE_REGEX = "frame_\\d+\\.png";
    private static final int ERROR_OUTPUT_LIMIT = 2000;

    private final String ffmpegPath;
    private final int framesPerSecond;
    private final Duration timeout;

    public FfmpegFrameExtractor(String ffmpegPath, int framesPerSecond, Duration timeout) {
        this.ffmpegPath = ffmpegPath;
        this.framesPerSecond = framesPerSecond;
        this.timeout = timeout;
    }

    @Override
    public List<Path> extract(Path videoFile, Path outputDirectory) {
        try {
            Files.createDirectories(outputDirectory);
            runFfmpeg(videoFile, outputDirectory);
            return listFrames(outputDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível extrair os frames de " + videoFile, e);
        }
    }

    private void runFfmpeg(Path videoFile, Path outputDirectory) throws IOException {
        Path output = Files.createTempFile("ffmpeg-", ".log");
        try {
            Process process = new ProcessBuilder(ffmpegPath,
                    "-hide_banner", "-loglevel", "error",
                    "-i", videoFile.toString(),
                    "-vf", "fps=" + framesPerSecond,
                    "-y", outputDirectory.resolve(FRAME_PATTERN).toString())
                    .redirectErrorStream(true)
                    .redirectOutput(output.toFile())
                    .start();

            if (!finishedInTime(process)) {
                process.destroyForcibly().onExit().join();
                throw new FrameExtractionException("O ffmpeg não terminou dentro do limite de " + timeout);
            }
            if (process.exitValue() != 0) {
                throw new FrameExtractionException("O ffmpeg saiu com código " + process.exitValue()
                        + ": " + lastChars(Files.readAllBytes(output)));
            }
        } finally {
            Files.deleteIfExists(output);
        }
    }

    private boolean finishedInTime(Process process) {
        try {
            return process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly().onExit().join();
            throw new FrameExtractionException("A extração dos frames foi interrompida", e);
        }
    }

    private static List<Path> listFrames(Path outputDirectory) throws IOException {
        try (Stream<Path> files = Files.list(outputDirectory)) {
            return files.filter(file -> file.getFileName().toString().matches(FRAME_FILE_REGEX))
                    .sorted()
                    .toList();
        }
    }

    private static String lastChars(byte[] output) {
        String text = new String(output, StandardCharsets.UTF_8).strip();
        return text.length() <= ERROR_OUTPUT_LIMIT ? text : text.substring(text.length() - ERROR_OUTPUT_LIMIT);
    }
}
