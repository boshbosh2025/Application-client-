package com.awd.conference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ConferenceApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void seedDataIsLoaded() throws Exception {
        mvc.perform(get("/api/conferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].title").value("Spring Boot & Angular Day"))
                .andExpect(jsonPath("$[0].date").value("2027-02-10"))
                .andExpect(jsonPath("$[0].organizers", hasSize(2)))
                .andExpect(jsonPath("$[0].organizers[0].picture").value("/images/organizers/o1.jpg"));

        mvc.perform(get("/api/organizers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void createOrganizerThenConference() throws Exception {
        mvc.perform(post("/api/organizers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Nour Hammami","email":"nour@esprit.tn",
                         "picture":"/images/organizers/o5.jpg","university":"ESPRIT"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").value(5));

        mvc.perform(post("/api/conferences").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"Angular Signals","description":"Atelier","date":"2027-06-01",
                         "nbrMax":2,"picture":"/images/conferences/c5.jpg",
                         "organizers":[{"id":5},{"id":1}]}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nbrReservation").value(0))
                .andExpect(jsonPath("$.organizers", hasSize(2)))
                .andExpect(jsonPath("$.organizers[1].name").value("Nour Hammami"));

        mvc.perform(get("/api/organizers/5/conferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        mvc.perform(post("/api/organizers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Copie","email":"BADIA.BOUHDID@esprit.tn"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void validationErrorsAreReported() throws Exception {
        mvc.perform(post("/api/conferences").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"","nbrMax":0}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.nbrMax").exists())
                .andExpect(jsonPath("$.errors.date").exists());

        mvc.perform(post("/api/conferences").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"Trop","date":"2027-06-01","nbrMax":10,"nbrReservation":11}"""))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/conferences").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"X","date":"2027-06-01","nbrMax":10,"organizers":[{"id":99}]}"""))
                .andExpect(status().isNotFound());
    }

    @Test
    void reservationRules() throws Exception {
        // Conférence 2 : 80 / 80 → complète
        mvc.perform(post("/api/conferences/2/reservations")).andExpect(status().isConflict());
        // Conférence 4 : 0 / 60
        mvc.perform(delete("/api/conferences/4/reservations")).andExpect(status().isConflict());
        mvc.perform(post("/api/conferences/4/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nbrReservation").value(1));
    }

    @Test
    void deletingOrganizerDetachesItFromConferences() throws Exception {
        mvc.perform(delete("/api/organizers/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/conferences/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizers", hasSize(1)));
        mvc.perform(get("/api/organizers/1")).andExpect(status().isNotFound());
    }

    @Test
    void addAndRemoveOrganizerOnConference() throws Exception {
        mvc.perform(put("/api/conferences/4/organizers/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizers", hasSize(2)));
        mvc.perform(delete("/api/conferences/4/organizers/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizers", hasSize(1)));
        mvc.perform(delete("/api/conferences/4/organizers/3")).andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsAngularDevServer() throws Exception {
        mvc.perform(options("/api/conferences")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));

        mvc.perform(get("/api/conferences").header(HttpHeaders.ORIGIN, "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }

    @Test
    void corsRejectsOtherOrigins() throws Exception {
        mvc.perform(options("/api/conferences")
                        .header(HttpHeaders.ORIGIN, "http://evil.example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE"))
                .andExpect(status().isForbidden());
    }

    @Test
    void swaggerDocsAreExposed() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/conferences']").exists())
                .andExpect(jsonPath("$.paths['/api/organizers']").exists());
    }
}
