package ma.inpt.mlregistry.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:mlregistry-context-test;DB_CLOSE_DELAY=-1")
class MlregistryApplicationTests {

	@Test
	void contextLoads() {
	}

}
