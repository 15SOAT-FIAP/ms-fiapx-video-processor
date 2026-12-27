package br.com.fiapx.ms_fiapx_video_processor.domain;

import br.com.fiapx.ms_fiapx_video_processor.domain.exception.InvalidVideoKeyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UploadedVideoTest {

    private static final UUID VIDEO_ID = UUID.fromString("3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90");

    @Test
    void shouldReadVideoIdFromOriginalFileKey() {
        UploadedVideo video = UploadedVideo.fromKey("videos/" + VIDEO_ID + "/original");

        assertThat(video.id()).isEqualTo(VIDEO_ID);
        assertThat(video.originalFileKey()).isEqualTo("videos/" + VIDEO_ID + "/original");
    }

    @Test
    void shouldPlaceResultNextToOriginalFile() {
        UploadedVideo video = UploadedVideo.fromKey("videos/" + VIDEO_ID + "/original");

        assertThat(video.resultFileKey()).isEqualTo("videos/" + VIDEO_ID + "/frames.zip");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "videos/not-a-uuid/original",
            "videos/3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90/frames.zip",
            "outros/3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90/original",
            "videos/3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90/original/extra"
    })
    void shouldRejectKeyOutsideExpectedFormat(String key) {
        assertThatThrownBy(() -> UploadedVideo.fromKey(key))
                .isInstanceOf(InvalidVideoKeyException.class)
                .hasMessageContaining("Chave de vídeo inválida");
    }
}
