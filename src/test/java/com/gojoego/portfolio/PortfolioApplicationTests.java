package com.gojoego.portfolio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PortfolioApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void homepageRenders(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("Building software that makes a positive impact on the world.")));
    }

    @Test
    void homepageFeaturesBothProjects(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Explore My Work")))
                .andExpect(content().string(containsString("id=\"projects\"")))
                .andExpect(content().string(containsString("The Moriah Project")))
                .andExpect(content().string(containsString("href=\"https://www.moriahproject.org\"")))
                .andExpect(content().string(containsString("Painting Gallery")))
                .andExpect(content().string(containsString("href=\"https://dianagallego.com\"")));
    }

    @Test
    void homepageIncludesSharedLayout(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Joe Gallego | Software Engineer</title>")))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(containsString("href=\"/#projects\"")))
                .andExpect(content().string(containsString("Joe Gallego")))
                .andExpect(content().string(containsString("href=\"https://github.com/gojoego\"")));
    }

    @Test
    void healthReportsUp(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("UP"));
    }
}
