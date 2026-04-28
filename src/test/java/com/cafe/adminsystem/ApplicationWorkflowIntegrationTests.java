package com.cafe.adminsystem;

import com.cafe.adminsystem.entity.Category;
import com.cafe.adminsystem.entity.Extra;
import com.cafe.adminsystem.entity.Order;
import com.cafe.adminsystem.entity.Product;
import com.cafe.adminsystem.entity.ProductSize;
import com.cafe.adminsystem.repository.CategoryRepository;
import com.cafe.adminsystem.repository.ExtraRepository;
import com.cafe.adminsystem.repository.OrderRepository;
import com.cafe.adminsystem.repository.ProductRepository;
import com.cafe.adminsystem.repository.UserRepository;
import com.cafe.adminsystem.service.BakongService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.reset;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApplicationWorkflowIntegrationTests {
	private static final MediaType JSON = MediaType.APPLICATION_JSON;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private ExtraRepository extraRepository;

	@MockBean
	private BakongService bakongService;

	@BeforeEach
	void setUp() {
		orderRepository.deleteAll();
		productRepository.deleteAll();
		categoryRepository.deleteAll();
		extraRepository.deleteAll();
		reset(bakongService);
	}

	@Test
	void registeredUserCannotLogIntoPanelUntilSuperAdminPromotesThem() throws Exception {
		String username = "staff-" + UUID.randomUUID().toString().substring(0, 8);
		String password = "secret123";

		mockMvc.perform(post("/api/auth/register")
						.contentType(JSON)
						.content(json(Map.of(
								"username", username,
								"password", password,
								"phone", "+85512345678"
						))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.phone").value("+85512345678"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(JSON)
						.content(json(Map.of("username", username, "password", password))))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Only ADMIN or SUPER_ADMIN can login to this panel"));

		Long userId = userRepository.findByUsername(username).orElseThrow().getId();
		String superAdminToken = loginAndGetToken("superadmin", "superadmin123");

		mockMvc.perform(put("/api/auth/users/{id}/role", userId)
						.header(HttpHeaders.AUTHORIZATION, bearer(superAdminToken))
						.contentType(JSON)
						.content(json(Map.of("role", "ADMIN"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));

		String promotedToken = loginAndGetToken(username, password);

		mockMvc.perform(get("/api/auth/profile")
						.header(HttpHeaders.AUTHORIZATION, bearer(promotedToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.phone").value("+85512345678"));
	}

	@Test
	void adminCannotReachSuperAdminOnlyUsersOrOrdersEndpoints() throws Exception {
		String adminToken = loginAndGetToken("admin", "admin123");
		String superAdminToken = loginAndGetToken("superadmin", "superadmin123");

		mockMvc.perform(get("/api/auth/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/orders")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/auth/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(superAdminToken)))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/orders")
						.header(HttpHeaders.AUTHORIZATION, bearer(superAdminToken)))
				.andExpect(status().isOk());
	}

	@Test
	void bakongOrderCreatedByAdminAutofillsStaffIdentityAndMarksPaidAfterPolling() throws Exception {
		Product product = createProduct("Iced Latte", new BigDecimal("3.50"), "Large", new BigDecimal("4.00"));
		Extra extra = createExtra("Caramel", new BigDecimal("0.25"));

		given(bakongService.generateMerchantPayment(anyString(), any(BigDecimal.class), eq("USD")))
				.willReturn(new BakongService.GeneratedKhqr("KHQR-TEST", "MD5-TEST"));
		given(bakongService.checkPaidByMd5("MD5-TEST")).willReturn(true);

		String adminToken = loginAndGetToken("admin", "admin123");

		MvcResult createResult = mockMvc.perform(post("/api/public/orders")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(JSON)
						.content(json(Map.of(
								"paymentMethod", "BAKONG_QR",
								"items", List.of(Map.of(
										"productId", product.getId(),
										"quantity", 1,
										"sizeName", "Large",
										"extraIds", List.of(extra.getId())
								))
						))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.buyerName").value("admin"))
				.andExpect(jsonPath("$.buyerPhone").value("+85510000002"))
				.andExpect(jsonPath("$.paymentMethod").value("BAKONG_QR"))
				.andExpect(jsonPath("$.billNumber").isString())
				.andExpect(jsonPath("$.qrContent").value("KHQR-TEST"))
				.andExpect(jsonPath("$.totalAmount").value(4.25))
				.andReturn();

		JsonNode createdJson = readTree(createResult);
		Long orderId = createdJson.path("id").asLong();
		assertThat(createdJson.path("billNumber").asText()).isEqualTo("INV-" + orderId);
		Order createdOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(createdOrder.getBuyerName()).isEqualTo("admin");
		assertThat(createdOrder.getBuyerPhone()).isEqualTo("+85510000002");
		assertThat(createdOrder.getStatus()).isEqualTo("PENDING");
		assertThat(createdOrder.getPaidAt()).isNull();
		assertThat(createdOrder.getMd5Hash()).isEqualTo("MD5-TEST");

		mockMvc.perform(get("/api/public/orders/{id}/payment-status", orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paymentStatus").value("PAID"))
				.andExpect(jsonPath("$.orderStatus").value("PAID"))
				.andExpect(jsonPath("$.billNumber").value("INV-" + orderId))
				.andExpect(jsonPath("$.paidAt").isNotEmpty());

		Order paidOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(paidOrder.getStatus()).isEqualTo("PAID");
		assertThat(paidOrder.getPaidAt()).isNotNull();
	}

	@Test
	void superAdminCanMarkCashOrderPaidAndAdminStillCannotManageIt() throws Exception {
		Product product = createProduct("Black Coffee", new BigDecimal("2.50"), "Hot", new BigDecimal("2.50"));
		String adminToken = loginAndGetToken("admin", "admin123");
		String superAdminToken = loginAndGetToken("superadmin", "superadmin123");

		MvcResult createResult = mockMvc.perform(post("/api/public/orders")
						.contentType(JSON)
						.content(json(Map.of(
								"buyerName", "Walk In",
								"buyerPhone", "+85599888777",
								"paymentMethod", "CASH",
								"items", List.of(Map.of(
										"productId", product.getId(),
										"quantity", 1,
										"sizeName", "Hot",
										"extraIds", List.of()
								))
						))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andReturn();

		Long orderId = readTree(createResult).path("id").asLong();

		mockMvc.perform(put("/api/orders/{id}/status", orderId)
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(JSON)
						.content(json(Map.of("status", "PAID"))))
				.andExpect(status().isForbidden());

		mockMvc.perform(put("/api/orders/{id}/status", orderId)
						.header(HttpHeaders.AUTHORIZATION, bearer(superAdminToken))
						.contentType(JSON)
						.content(json(Map.of("status", "PAID"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAID"))
				.andExpect(jsonPath("$.paidAt").isNotEmpty());

		Order paidOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(paidOrder.getPaidAt()).isNotNull();
	}

	private String loginAndGetToken(String username, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(JSON)
						.content(json(Map.of("username", username, "password", password))))
				.andExpect(status().isOk())
				.andReturn();
		return readTree(result).path("token").asText();
	}

	private Product createProduct(String name, BigDecimal basePrice, String sizeName, BigDecimal sizePrice) {
		Category category = Category.builder()
				.name("Category-" + UUID.randomUUID().toString().substring(0, 8))
				.createdAt(OffsetDateTime.now())
				.build();
		category = categoryRepository.save(category);

		Product product = Product.builder()
				.name(name)
				.description(name + " description")
				.category(category)
				.image(null)
				.price(basePrice)
				.discountPercent(BigDecimal.ZERO)
				.available(true)
				.createdAt(OffsetDateTime.now())
				.build();

		ProductSize size = ProductSize.builder()
				.product(product)
				.sizeName(sizeName)
				.price(sizePrice)
				.build();
		product.getSizes().add(size);

		return productRepository.save(product);
	}

	private Extra createExtra(String name, BigDecimal price) {
		Extra extra = Extra.builder()
				.name(name + "-" + UUID.randomUUID().toString().substring(0, 8))
				.price(price)
				.build();
		return extraRepository.save(extra);
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}

	private String json(Object value) throws Exception {
		return objectMapper.writeValueAsString(value);
	}

	private JsonNode readTree(MvcResult result) throws Exception {
		return objectMapper.readTree(result.getResponse().getContentAsString());
	}
}
