package digit;


import org.egov.tracer.config.TracerConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

import static digit.config.ServiceConstants.*;

@Import({ TracerConfiguration.class })
@SpringBootApplication
@ComponentScan(basePackages = { DIGIT, DIGIT_WEB_CONTROLLER , DIGTI_CONFIG})
public class Main {


    public static void main(String[] args) throws Exception {
        SpringApplication.run(Main.class, args);
    }

}
