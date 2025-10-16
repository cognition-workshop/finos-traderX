package finos.traderx.positionservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class ExportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testExportPositionsEndpoint() throws Exception {
        mockMvc.perform(get("/export/positions"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    @Test
    public void testExportPositionsWithAccountFilter() throws Exception {
        mockMvc.perform(get("/export/positions?accountId=1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    @Test
    public void testExportPositionsWithDateRange() throws Exception {
        mockMvc.perform(get("/export/positions?startDate=2024-01-01&endDate=2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    @Test
    public void testExportTradesEndpoint() throws Exception {
        mockMvc.perform(get("/export/trades"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    @Test
    public void testExportTradesWithAccountFilter() throws Exception {
        mockMvc.perform(get("/export/trades?accountId=1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    @Test
    public void testExportWithInvalidDateFormat() throws Exception {
        mockMvc.perform(get("/export/positions?startDate=invalid-date"))
                .andExpect(status().isBadRequest());
    }
}
