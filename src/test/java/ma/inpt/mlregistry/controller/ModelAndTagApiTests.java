package ma.inpt.mlregistry.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.repository.ModelRepository;
import ma.inpt.mlregistry.repository.TagRepository;
import ma.inpt.mlregistry.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:mlregistry-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ModelAndTagApiTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepository;
    @Autowired ModelRepository modelRepository;
    @Autowired TagRepository tagRepository;

    private User owner;

    @BeforeEach
    void setUp() {
        modelRepository.deleteAll();
        tagRepository.deleteAll();
        userRepository.deleteAll();
        owner = new User();
        owner.setFirstName("Ada");
        owner.setLastName("Lovelace");
        owner = userRepository.save(owner);
    }

    @Test
    void createModelReturnsCompleteModelAndTagsAreAStringArray() throws Exception {
        String body = """
            {"name":"Classifier","description":"A useful classifier","framework":"sklearn","version":"1.0","artifactUrl":"https://example.com/model","owner":"%s","tags":["Python","python","NLP"]}
            """.formatted(owner.getId());

        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.artifactUrl").value("https://example.com/model"))
            .andExpect(jsonPath("$.downloads").value(0))
            .andExpect(jsonPath("$.owner.firstName").value("Ada"))
            .andExpect(jsonPath("$.tags", hasSize(2)));

        mvc.perform(get("/tags"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0]").value("nlp"))
            .andExpect(jsonPath("$[1]").value("python"));

        mvc.perform(get("/models").param("tag", "PYTHON").param("page", "1").param("limit", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    void listAndUserRoutesReturnPaginatedPreviewsWithDescriptionExcerpt() throws Exception {
        String body = """
            {"name":"Classifier","description":"A useful classifier description longer than fifty characters","framework":"sklearn","version":"1.0","artifactUrl":"https://example.com/model","owner":"%s","tags":[]}
            """.formatted(owner.getId());
        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());

        mvc.perform(get("/models").param("page", "1").param("limit", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.data[0].description").value(org.hamcrest.Matchers.hasLength(50)))
            .andExpect(jsonPath("$.data[0].artifactUrl").doesNotExist());

        mvc.perform(get("/users/{id}/models", owner.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    void modelListPaginatesInPublicationDateOrder() throws Exception {
        String template = """
            {"name":"%s","description":"A useful model","framework":"pytorch","version":"1.0","artifactUrl":"https://example.com/model","owner":"%s"}
            """;
        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON)
                .content(template.formatted("First", owner.getId())))
            .andExpect(status().isCreated());
        Thread.sleep(10);
        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON)
                .content(template.formatted("Second", owner.getId())))
            .andExpect(status().isCreated());

        mvc.perform(get("/models").param("page", "1").param("limit", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(2))
            .andExpect(jsonPath("$.data", hasSize(1)))
            .andExpect(jsonPath("$.data[0].name").value("Second"));
        mvc.perform(get("/models").param("page", "2").param("limit", "1"))
            .andExpect(jsonPath("$.data[0].name").value("First"));
    }

    @Test
    void rejectsInvalidFieldsAndUnknownOwner() throws Exception {
        String badFramework = """
            {"name":"Classifier","description":"A useful classifier","framework":"invalid","version":"1.0","artifactUrl":"https://example.com/model","owner":"%s"}
            """.formatted(owner.getId());
        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content(badFramework))
            .andExpect(status().isBadRequest());

        String missingOwner = """
            {"name":"Classifier","description":"A useful classifier","framework":"sklearn","version":"1.0","artifactUrl":"https://example.com/model","owner":"absent"}
            """;
        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content(missingOwner))
            .andExpect(status().isNotFound());

        mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content("{broken"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void mapsInvalidParametersUnsupportedMethodsAndUnknownRoutesToClientStatuses() throws Exception {
        mvc.perform(get("/models").param("page", "not-a-number"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Invalid Parameter"));

        mvc.perform(put("/models"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.error").exists())
            .andExpect(jsonPath("$.message").exists());

        mvc.perform(get("/route-that-does-not-exist"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").exists())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void patchDoesNotAllowOwnerChangesAndDeleteRemovesModel() throws Exception {
        String body = """
            {"name":"Classifier","description":"A useful classifier","framework":"sklearn","version":"1.0","artifactUrl":"https://example.com/model","owner":"%s"}
            """.formatted(owner.getId());
        String response = mvc.perform(post("/models").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asText();

        mvc.perform(patch("/models/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"owner\":\"another\"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(patch("/models/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"version\":\"  \"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(delete("/models/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/models/{id}", id)).andExpect(status().isNotFound());
    }
}
