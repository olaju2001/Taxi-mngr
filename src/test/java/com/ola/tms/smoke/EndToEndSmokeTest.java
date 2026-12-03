package com.ola.tms.smoke;

import com.ola.tms.TmsApplication;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = TmsApplication.class)
@AutoConfigureMockMvc
@DirtiesContext
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EndToEndSmokeTest {

    @Autowired
    MockMvc mvc;

    @Test
    @Order(1)
    @WithMockUser(roles = "DISPATCHER")
    void dispatcher_pullsThenListsTasks() throws Exception {
        mvc.perform(post("/api/tasks/pull"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created", greaterThan(0)));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    @Order(2)
    @WithMockUser(roles = "DISPATCHER")
    void dispatcher_assignsFirstTask() throws Exception {
        MvcResult pull = mvc.perform(post("/api/tasks/pull"))
                .andExpect(status().isOk()).andReturn();

        MvcResult list = mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk()).andReturn();

        // Extract the id of the first task
        String body = list.getResponse().getContentAsString();
        int idStart = body.indexOf("\"id\":") + 5;
        int idEnd = body.indexOf(",", idStart);
        String taskId = body.substring(idStart, idEnd).trim();

        mvc.perform(post("/api/tasks/" + taskId + "/assign")
                .contentType("application/json")
                .content("""
                       {"pairs": [{"driverId": 1, "taxiId": 1}]}
                       """))
                .andExpect(status().isOk());
    }
}
