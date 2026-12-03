package com.ola.tms.web;

import com.ola.tms.TmsApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TmsApplication.class)
@AutoConfigureMockMvc
class TaskControllerSecurityTest {

    @Autowired MockMvc mvc;

    @Test
    @WithMockUser(roles = "DRIVER")
    void driver_cannotPullTasks() throws Exception {
        mvc.perform(post("/api/tasks/pull"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymous_cannotPullTasks() throws Exception {
        mvc.perform(post("/api/tasks/pull"))
                .andExpect(status().isUnauthorized());
    }
}
