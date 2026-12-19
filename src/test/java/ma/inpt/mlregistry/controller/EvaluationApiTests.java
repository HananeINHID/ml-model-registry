package ma.inpt.mlregistry.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

import ma.inpt.mlregistry.entity.MlModel;
import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.repository.EvaluationRepository;
import ma.inpt.mlregistry.repository.ModelRepository;
import ma.inpt.mlregistry.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:evaluation-api-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class EvaluationApiTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired EvaluationRepository evaluations;
    @Autowired ModelRepository models;
    @Autowired UserRepository users;
    private String authorId;
    private String modelId;

    @BeforeEach
    void setUp() {
        evaluations.deleteAll();
        models.deleteAll();
        users.deleteAll();
        User owner = new User();
        owner.setEmail("owner@example.com");
        owner = users.save(owner);
        User author = new User();
        author.setFirstName("Sara");
        author.setEmail("author@example.com");
        authorId = users.save(author).getId();
        MlModel model = new MlModel();
        model.setName("Classifier");
        model.setDescription("A useful classifier");
        model.setFramework("sklearn");
        model.setVersion("1.0");
        model.setArtifactUrl("https://example.com/model");
        model.setOwner(owner);
        modelId = models.save(model).getId();
    }

    private String body(String metric, double value, String author, String model) throws Exception {
        return json.writeValueAsString(Map.of("metric", metric, "value", value,
                "author", author, "model", model, "datasetName", "Test set", "comment", "Baseline"));
    }

    private String create(String metric, double value) throws Exception {
        String response = mvc.perform(post("/evaluations").contentType(MediaType.APPLICATION_JSON)
                .content(body(metric, value, authorId, modelId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author.firstName").value("Sara"))
                .andExpect(jsonPath("$.model").value(modelId))
                .andExpect(jsonPath("$.publishDate").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asText();
    }

    @Test
    void listsByModelAndAuthorAndDeletes() throws Exception {
        String id = create("accuracy", 0.8);
        create("mae", 2.0);
        mvc.perform(get("/evaluations").param("page", "1").param("limit", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.data.length()").value(1));
        mvc.perform(get("/models/{id}/evaluations", modelId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
        mvc.perform(get("/users/{id}/evaluations", authorId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
        mvc.perform(delete("/evaluations/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(delete("/evaluations/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void validatesMetricRanges() throws Exception {
        for (String metric : new String[]{"accuracy", "f1", "auc"}) {
            create(metric, 0);
            create(metric, 1);
            for (double value : new double[]{-0.01, 1.01}) reject(metric, value);
        }
        for (String metric : new String[]{"rmse", "mae"}) {
            create(metric, 0);
            create(metric, 12.5);
            reject(metric, -0.01);
        }
        reject("unknown", 0.5);
    }

    private void reject(String metric, double value) throws Exception {
        mvc.perform(post("/evaluations").contentType(MediaType.APPLICATION_JSON)
                .content(body(metric, value, authorId, modelId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
    }

    @Test
    void returnsNotFoundForMissingReferences() throws Exception {
        mvc.perform(get("/models/missing/evaluations")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(get("/users/missing/evaluations")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        for (String request : new String[]{body("f1", 0.5, "missing", modelId),
                body("f1", 0.5, authorId, "missing")}) {
            mvc.perform(post("/evaluations").contentType(MediaType.APPLICATION_JSON).content(request))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }
    }

    @Test
    void preventsDeletingReferencedAuthorOrModel() throws Exception {
        create("f1", 0.5);
        mvc.perform(delete("/users/{id}", authorId)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USER_HAS_DEPENDENCIES"));
        mvc.perform(delete("/models/{id}", modelId)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MODEL_HAS_DEPENDENCIES"));
    }
}
