package finos.traderx.positionservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetPortfolioSummaryEndpoint() throws Exception {
        mockMvc.perform(get("/analytics/portfolio-summary/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").exists())
                .andExpect(jsonPath("$.totalPositions").exists())
                .andExpect(jsonPath("$.totalTrades").exists());
    }

    @Test
    public void testGetPortfolioSummaryWithInvalidAccount() throws Exception {
        mockMvc.perform(get("/analytics/portfolio-summary/0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetSecurityAnalyticsEndpoint() throws Exception {
        mockMvc.perform(get("/analytics/security-analytics/1"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetOverallAnalyticsEndpoint() throws Exception {
        mockMvc.perform(get("/analytics/overall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAccounts").exists())
                .andExpect(jsonPath("$.totalPositions").exists())
                .andExpect(jsonPath("$.totalTrades").exists());
    }
}
