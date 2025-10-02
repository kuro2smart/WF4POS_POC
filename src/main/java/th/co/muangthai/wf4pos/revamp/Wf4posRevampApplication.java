package th.co.muangthai.wf4pos.revamp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class Wf4posRevampApplication extends SpringBootServletInitializer {

    // นี่คือ Main method สำหรับรันแบบ JAR (embedded)
    public static void main(String[] args) {
        SpringApplication.run(Wf4posRevampApplication.class, args);
    }

    // นี่คือ method สำคัญสำหรับรันแบบ WAR บน External Container (Tomcat)
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(Wf4posRevampApplication.class);
    }
}
