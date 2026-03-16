package converter.table;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDateTime;

@SpringBootApplication
@Slf4j
public class ConverterTableApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConverterTableApplication.class, args);
		log.info("===============START=============== \nServer time at start: {}", LocalDateTime.now());
	}

}
