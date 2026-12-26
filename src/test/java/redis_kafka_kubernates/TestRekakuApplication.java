package redis_kafka_kubernates;

import org.springframework.boot.SpringApplication;

public class TestRekakuApplication {

	public static void main(String[] args) {
		SpringApplication.from(RekakuApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
