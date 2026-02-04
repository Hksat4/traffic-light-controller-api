package com.example.trafficlight.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IntersectionControllerIT {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Test
    void createAndGetState() throws Exception {
        String createResp = mvc.perform(post("/api/intersections")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.intersectionId", not(isEmptyString())))
                .andReturn().getResponse().getContentAsString();

        String id = om.readTree(createResp).get("intersectionId").asText();

        mvc.perform(get("/api/intersections/" + id + "/state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.intersectionId", is(id)))
                .andExpect(jsonPath("$.colors.NORTH", anyOf(is("GREEN"), is("RED"), is("YELLOW"))));
    }

    @Test
    void changingToConflictingSequenceReturns400() throws Exception {
        String createResp = mvc.perform(post("/api/intersections")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String id = om.readTree(createResp).get("intersectionId").asText();

        String bad = "{\"steps\":[{\"durationMillis\":1000,\"colors\":{\"NORTH\":\"GREEN\",\"SOUTH\":\"RED\",\"EAST\":\"GREEN\",\"WEST\":\"RED\"}}]}";

        mvc.perform(post("/api/intersections/" + id + "/commands/sequence")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bad))
                .andExpect(status().isBadRequest());
    }
}
