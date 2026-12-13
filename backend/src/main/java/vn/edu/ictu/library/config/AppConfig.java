package vn.edu.ictu.library.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    /** Clock được inject để unit test có thể "đóng băng" thời gian khi kiểm tra tiền phạt. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
