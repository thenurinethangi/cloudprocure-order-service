package com.cloudprocure.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.cloudprocure.order.service.OrderApplicationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"debug=false",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:orders;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"cloudprocure.reconciliation.fixed-delay=3600000",
		"management.endpoints.web.exposure.include=health",
		"management.endpoint.health.probes.enabled=true"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderServiceApplicationTests {
	@Autowired MockMvc mockMvc;
	@Autowired OrderApplicationService orderApplicationService;

	@Test
	void exposesHealthForPlatformChecks() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void listsOrdersWithDefaultAndExplicitCreatedAtSorting() throws Exception {
		orderApplicationService.list(null, null, null, null, null, null,
				PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt")));

		mockMvc.perform(get("/api/orders").param("size", "50"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());

		mockMvc.perform(get("/api/orders")
						.param("size", "5")
						.param("sort", "createdAt,desc"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
	}

}
