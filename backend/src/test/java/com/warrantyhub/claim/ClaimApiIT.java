package com.warrantyhub.claim;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Runs against a real PostgreSQL given by DB_URL / DB_USER / DB_PASSWORD. Deletes all claims in it. */
@SpringBootTest
@AutoConfigureMockMvc
class ClaimApiIT {

    private static final String VALID_CLAIM = """
            {"customerName":"Nimal Perera","productName":"Air Fryer X2",
             "serialNumber":"AF-1001","issue":"Does not heat"}""";

    @Autowired
    MockMvc mvc;

    @Autowired
    ClaimRepository claims;

    @BeforeEach
    void emptyTable() {
        claims.deleteAll();
    }

    @Test
    void submitsAndListsAClaim() throws Exception {
        submit();

        mvc.perform(get("/api/claims"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].serialNumber").value("AF-1001"))
                .andExpect(jsonPath("$[0].status").value("SUBMITTED"));
    }

    @Test
    void filtersByStatus() throws Exception {
        changeStatus(submit(), "IN_REVIEW").andExpect(status().isOk());
        submit();

        mvc.perform(get("/api/claims").param("status", "IN_REVIEW"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void rejectsAnInvalidTransition() throws Exception {
        changeStatus(submit(), "APPROVED")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A claim cannot move from SUBMITTED to APPROVED"));
    }

    @Test
    void rejectsABlankField() throws Exception {
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CLAIM.replace("Nimal Perera", " ")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForAnUnknownClaim() throws Exception {
        changeStatus(UUID.randomUUID().toString(), "IN_REVIEW").andExpect(status().isNotFound());
    }

    private String submit() throws Exception {
        String body = mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(VALID_CLAIM))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions changeStatus(String id, String next) throws Exception {
        return mvc.perform(patch("/api/claims/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + next + "\"}"));
    }
}
