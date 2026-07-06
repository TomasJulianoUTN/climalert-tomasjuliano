package com.climalert;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "weatherapi.key=test-key",
        "spring.mail.username=test@example.com",
        "spring.mail.password=test-password"
})
class ClimalertApplicationTests {

    @Test
    void contextLoads() {
    }

}
