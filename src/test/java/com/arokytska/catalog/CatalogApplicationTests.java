package com.arokytska.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainersConfiguration.class)
class CatalogApplicationTests {

	@Test
	void contextLoads() {
	}

}
