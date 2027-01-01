package com.brainfartiothesis;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@EnableScheduling
@ActiveProfiles("test")
class BrainfartIoThesisApplicationTests {

    @Test
    void contextLoads() {
    }

}
