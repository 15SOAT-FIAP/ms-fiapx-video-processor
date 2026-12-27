package br.com.fiapx.ms_fiapx_video_processor.adapters.gateways;

import br.com.fiapx.ms_fiapx_video_processor.domain.FramePackager;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class ZipFramePackager implements FramePackager {

    @Override
    public Path pack(List<Path> frames, Path targetFile) {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(targetFile))) {
            for (Path frame : frames) {
                zip.putNextEntry(new ZipEntry(frame.getFileName().toString()));
                Files.copy(frame, zip);
                zip.closeEntry();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível gerar o arquivo " + targetFile, e);
        }
        return targetFile;
    }
}
