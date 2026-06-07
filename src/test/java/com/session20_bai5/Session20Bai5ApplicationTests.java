package com.session20_bai5;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.session20_bai5.dto.CheckoutItemRequest;
import com.session20_bai5.dto.CheckoutRequest;
import com.session20_bai5.dto.LoginRequest;
import com.session20_bai5.repository.AuthSessionRepository;
import com.session20_bai5.repository.FanAccountRepository;
import com.session20_bai5.repository.TicketCategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class Session20Bai5ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FanAccountRepository fanAccountRepository;

    @Autowired
    private TicketCategoryRepository ticketCategoryRepository;

    @Autowired
    private AuthSessionRepository authSessionRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void testFullWorkflow() throws Exception {
        // 1. Đăng nhập thành công để nhận Token
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("fan1@gmail.com");
        loginRequest.setPassword("123456");

        MvcResult loginResult = mockMvc.perform(post("/api/concert/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andReturn();

        String responseBody = loginResult.getResponse().getContentAsString();
        Map<?, ?> responseMap = objectMapper.readValue(responseBody, Map.class);
        String accessToken = (String) responseMap.get("accessToken");

        // 2. Gọi API xem vé khả dụng (Kiểm tra dữ liệu trả về đã được gom nhóm bằng Stream)
        mockMvc.perform(get("/api/concert/tickets/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.*", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$['Concert Anh Trai Say Hi']", hasSize(3))) // VVIP, VIP, GA (excluding SOLD_OUT_CAT)
                .andExpect(jsonPath("$['Concert Anh Trai Vuot Ngan Chong Gai']", hasSize(3)));

        // 3. Gọi API Chốt đơn khi Mock API QR hoạt động bình thường (SUCCESS và có link QR)
        CheckoutItemRequest item = new CheckoutItemRequest();
        item.setTicketCategoryId(1L); // VVIP của Concert 1
        item.setQuantity(2);

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setItems(List.of(item));

        mockMvc.perform(post("/api/concert/bookings/checkout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(checkoutRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.status", is("SUCCESS")))
                .andExpect(jsonPath("$.qrCodeUrl", containsString("https://mock.com/qr/")));

        // 4. Thực hiện đăng xuất
        mockMvc.perform(post("/api/concert/auth/logout")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Đăng xuất thành công")));

        // 5. Lấy Access Token cũ gọi lại API Chốt đơn (Filter phải bắt được token đã revoke và trả mã 401)
        mockMvc.perform(post("/api/concert/bookings/checkout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(checkoutRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error", containsString("Phiên đăng nhập đã hết hạn hoặc bị thu hồi")));
    }
}
