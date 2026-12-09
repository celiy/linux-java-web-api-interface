package com.jwai.linux_jwai;

import com.jwai.linux_jwai.system.CommandLine;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LinuxJwaiApplicationTests {

	@Test
	void contextLoads() {
		CommandLineTests.run();
	}
}
