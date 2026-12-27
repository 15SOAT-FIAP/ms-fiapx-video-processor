package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ZipFramePackagerTest {

    private final ZipFramePackager packager = new ZipFramePackager();

    @TempDir
    Path tempDir;

    @Test
    void shouldPackEachFrameAsEntryWithItsFileName() throws IOException {
        Path first = Files.writeString(tempDir.resolve("frame_0001.png"), "primeiro");
        Path second = Files.writeString(tempDir.resolve("frame_0002.png"), "segundo");

        Path zipFile = packager.pack(List.of(first, second), tempDir.resolve("frames.zip"));

        try (ZipFile zip = new ZipFile(zipFile.toFile())) {
            assertThat(zip.stream().map(ZipEntry::getName)).containsExactly("frame_0001.png", "frame_0002.png");
            assertThat(zip.getInputStream(zip.getEntry("frame_0002.png")).readAllBytes()).asString().isEqualTo("segundo");
        }
    }

    @Test
    void shouldFailWhenFrameDoesNotExist() {
        Path missing = tempDir.resolve("frame_0001.png");
        Path target = tempDir.resolve("frames.zip");

        assertThatThrownBy(() -> packager.pack(List.of(missing), target))
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("frames.zip");
    }
}
