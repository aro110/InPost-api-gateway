package pl.inpost.gateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesOpenApiSpecificationForPointsEndpoint() throws Exception {
        mockMvc.perform(get("/v3/api-docs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("InPost API Gateway"))
                .andExpect(jsonPath("$.paths['/api/v1/points'].get.tags", hasItem("Points")))
                .andExpect(jsonPath("$.paths['/api/v1/points'].get.responses.400.description").value("Invalid request parameters"))
                .andExpect(jsonPath("$.paths['/api/v1/points'].get.responses.502.description").value("InPost API request failed"))
                .andExpect(jsonPath("$.paths['/api/v1/points'].get.responses.503.description").value("InPost API is temporarily unavailable"));
    }
}
