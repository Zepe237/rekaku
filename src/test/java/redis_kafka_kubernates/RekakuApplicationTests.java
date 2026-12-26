package redis_kafka_kubernates;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class RekakuApplicationTests {

	@Test
	void contextLoads() {
	}

}
