package pl.inpost.gateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.inpost.gateway.api.model.PointsResponse;
import pl.inpost.gateway.application.PointQueryService;
import pl.inpost.gateway.infrastructure.inpost.InvalidUpstreamRequestException;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PointController.class)
class PointControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PointQueryService pointQueryService;

    @Test
    void returnsPaginatedPoints() throws Exception {
        when(pointQueryService.getPoints(2, 10))
                .thenReturn(new PointsResponse(0, 2, 10, 0, List.of()));

        mockMvc.perform(get("/api/v1/points")
                        .param("page", "2")
                        .param("perPage", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.perPage").value(10));

        verify(pointQueryService).getPoints(2, 10);
    }

    @Test
    void rejectsInvalidPagination() throws Exception {
        mockMvc.perform(get("/api/v1/points")
                        .param("page", "0")
                        .param("perPage", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadGatewayWhenUpstreamRejectsGatewayRequest() throws Exception {
        when(pointQueryService.getPoints(1, 25))
                .thenThrow(new InvalidUpstreamRequestException("InPost API rejected gateway request"));

        mockMvc.perform(get("/api/v1/points"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("InPost API rejected gateway request"));
    }
}
