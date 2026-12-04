package com.quantitymeasurement.controller;

import com.quantitymeasurement.repository.jpa.QuantityMeasurementJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuantityMeasurementRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuantityMeasurementJpaRepository repository;

    @BeforeEach
    void clearMeasurementHistory() {
        repository.deleteAll();
    }

    @Test
    void shouldConvertMeasurementsAndPersistOperationHistory() throws Exception {
        mockMvc.perform(post("/api/measurements/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "measurement": {"value": 1.0, "unitName": "FEET"},
                                  "targetUnitName": "INCHES"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(12.0))
                .andExpect(jsonPath("$.unitName").value("INCHES"));

        mockMvc.perform(get("/api/measurements/history")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].operation").value("CONVERT"))
                .andExpect(jsonPath("$[0].unitName").value("INCHES"));
    }

    @Test
    void shouldAcceptXmlRequestsAndReturnXml() throws Exception {
        mockMvc.perform(post("/api/measurements/convert")
                        .contentType(MediaType.APPLICATION_XML)
                        .accept(MediaType.APPLICATION_XML)
                        .content("""
                                <QuantityConversionRequest>
                                  <measurement>
                                    <value>1.0</value>
                                    <unitName>FEET</unitName>
                                  </measurement>
                                  <targetUnitName>INCHES</targetUnitName>
                                </QuantityConversionRequest>
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_XML));
    }

    @Test
    void shouldExposeComparisonArithmeticAndDivisionOperations() throws Exception {
        mockMvc.perform(post("/api/measurements/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "first": {"value": 1.0, "unitName": "FEET"},
                                  "second": {"value": 12.0, "unitName": "INCHES"}
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equal").value(true));

        mockMvc.perform(post("/api/measurements/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "first": {"value": 1.0, "unitName": "FEET"},
                                  "second": {"value": 12.0, "unitName": "INCHES"}
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(2.0))
                .andExpect(jsonPath("$.unitName").value("FEET"));

        mockMvc.perform(post("/api/measurements/divide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "first": {"value": 2.0, "unitName": "FEET"},
                                  "second": {"value": 1.0, "unitName": "FEET"}
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratio").value(2.0));
    }

    @Test
    void shouldReturnBadRequestForInvalidRequestBody() throws Exception {
        mockMvc.perform(post("/api/measurements/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "measurement": {"value": 1.0, "unitName": "FEET"},
                                  "targetUnitName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldExposeOpenApiAndHealthEndpoints() throws Exception {
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
