package ma.formation.msa.tpjms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@SpringBootApplication
@EnableJms
public class TpJmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(TpJmsApplication.class, args);
    }
}
