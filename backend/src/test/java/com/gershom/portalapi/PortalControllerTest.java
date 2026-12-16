package com.gershom.portalapi;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PortalControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void publicEndpointNeedsNoToken() throws Exception {
        mvc.perform(get("/api/public/hello"))
           .andExpect(status().isOk());
    }

    @Test
    void meWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/me"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void meWithTokenReturnsTheUser() throws Exception {
        mvc.perform(get("/api/me").with(jwt().jwt(j -> j.subject("alice"))))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void adminStatsIsForbiddenForNormalUsers() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user"))))
           .andExpect(status().isForbidden());
    }

    @Test
    void adminStatsWorksForAdmins() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin"))))
           .andExpect(status().isOk());
    }
}
