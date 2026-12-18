package ma.inpt.mlregistry.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.inpt.mlregistry.entity.MlModel;
import ma.inpt.mlregistry.entity.User;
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

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:user-api-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class UserApiTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired ModelRepository models;

    @BeforeEach
    void cleanDatabase() {
        models.deleteAll();
        users.deleteAll();
    }

    private String createUser(String email) throws Exception {
        String body = """
            {"title":"Ms","firstName":"Sara","lastName":"Amrani","email":"%s",
             "location":{"street":"12 Rue Atlas","city":"Rabat","state":"Rabat","country":"Morocco","timezone":"+7:00"}}
            """.formatted(email);
        String response = mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.registerDate").isNotEmpty())
                .andExpect(jsonPath("$.location.city").value("Rabat"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asText();
    }

    @Test
    void createReadListUpdateAndDelete() throws Exception {
        String id = createUser("sara@example.com");
        mvc.perform(get("/users").param("page", "1").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.limit").value(5))
                .andExpect(jsonPath("$.data[0].id").value(id))
                .andExpect(jsonPath("$.data[0].email").doesNotExist());
        mvc.perform(get("/users/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sara@example.com"));
        mvc.perform(patch("/users/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Salma\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Salma"))
                .andExpect(jsonPath("$.lastName").value("Amrani"));
        mvc.perform(delete("/users/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/users/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(patch("/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/users/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateEmailAndEmailInPatch() throws Exception {
        String id = createUser("sara@example.com");
        String body = """
            {"firstName":"Sara","lastName":"Amrani","email":"SARA@example.com",
             "location":{"street":"12 Rue Atlas","city":"Rabat","state":"Rabat","country":"Morocco","timezone":"-1:00"}}
            """;
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
        mvc.perform(patch("/users/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"other@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
    }

    @Test
    void refusesDeletionWhenUserOwnsAModel() throws Exception {
        String id = createUser("owner@example.com");
        User owner = users.findById(id).orElseThrow();
        MlModel model = new MlModel();
        model.setName("Classifier");
        model.setDescription("A useful classifier");
        model.setFramework("sklearn");
        model.setVersion("1.0");
        model.setArtifactUrl("https://example.com/model");
        model.setOwner(owner);
        models.saveAndFlush(model);
        mvc.perform(delete("/users/{id}", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USER_HAS_DEPENDENCIES"));
        mvc.perform(get("/users/{id}", id)).andExpect(status().isOk());
    }
}
