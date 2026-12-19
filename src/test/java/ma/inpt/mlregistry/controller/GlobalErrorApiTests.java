package ma.inpt.mlregistry.controller;

import ma.inpt.mlregistry.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:global-error-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class GlobalErrorApiTests {

    @Autowired MockMvc mvc;

    @Test
    void reportsUnknownRoute() throws Exception {
        mvc.perform(get("/route-that-does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PATH_NOT_FOUND"));
    }

    @Test
    void reportsInvalidPaginationParameters() throws Exception {
        mvc.perform(get("/users").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
        mvc.perform(get("/evaluations").param("limit", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
    }

    @Test
    void reportsInvalidBodyAndMissingResource() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
        mvc.perform(post("/evaluations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
        mvc.perform(patch("/users/missing").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"x@example.com\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
        mvc.perform(get("/users/missing"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void hidesUnexpectedExceptionDetails() {
        var response = new GlobalExceptionHandler().handleGeneralException(new RuntimeException("internal detail"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("SERVER_ERROR", response.getBody().get("code"));
        assertFalse(response.getBody().toString().contains("internal detail"));
    }
}
