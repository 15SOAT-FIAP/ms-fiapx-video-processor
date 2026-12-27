package br.com.fiapx.ms_fiapx_video_processor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "processor.aws.bucket=fiapx-videos-test")
class MsFiapxVideoProcessorApplicationTests {

	@Test
	void contextLoads() {
	}

}
