package com.gojoego.portfolio;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.DigestUtils;
import org.springframework.web.servlet.resource.ResourceUrlProvider;

import static org.assertj.core.api.Assertions.assertThat;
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

    @ParameterizedTest
    @ValueSource(strings = {"/", "/about", "/projects/moriah", "/projects/painting-gallery", "/health", "/css/app.css"})
    void responsesIncludeSecurityHeaders(String path, @Autowired MockMvc mvc) throws Exception {
        getWithSecurityHeaders(mvc, path);
    }

    private ResultActions getWithSecurityHeaders(MockMvc mvc, String path) throws Exception {
        return mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy",
                        "default-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=()"));
    }

    @Test
    void homepageLinksToCacheableStylesheet(@Autowired MockMvc mvc) throws Exception {
        byte[] css = mvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andReturn().getResponse().getContentAsByteArray();
        String url = "/css/app-" + DigestUtils.md5DigestAsHex(css) + ".css";

        mvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"" + url + "\"")));
        getWithSecurityHeaders(mvc, url)
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andExpect(content().bytes(css))
                .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"));
    }

    @Test
    void bootstrapAssetsAreServedLocally(@Autowired MockMvc mvc) throws Exception {
        String script = "/vendor/bootstrap/bootstrap.bundle.min.js";
        mvc.perform(get("/"))
                .andExpect(content().string(containsString("data-bs-theme=\"dark\"")))
                .andExpect(content().string(containsString("src=\"" + script + "\"")));

        getWithSecurityHeaders(mvc, script)
                .andExpect(header().string("Content-Type", containsString("javascript")))
                .andExpect(content().string(containsString("Bootstrap v5.")));
        getWithSecurityHeaders(mvc, "/vendor/bootstrap/bootstrap-icons.svg")
                .andExpect(content().contentTypeCompatibleWith("image/svg+xml"))
                .andExpect(content().string(containsString("<symbol")));
    }

    @Test
    void bootstrapCssUsesSameOriginImages(@Autowired MockMvc mvc) throws Exception {
        String css = mvc.perform(get("/css/app.css")).andReturn().getResponse().getContentAsString();
        assertThat(css).contains("--bs-btn-bg", "--bs-body-bg: var(--background)", "url(")
                .doesNotContain("data:", "@import");

        var urls = Pattern.compile("url\\(([^)]+)\\)").matcher(css);
        while (urls.find()) {
            String path = urls.group(1).replace("\"", "");
            assertThat(path).startsWith("/vendor/bootstrap/").endsWith(".svg");
            getWithSecurityHeaders(mvc, path).andExpect(content().contentTypeCompatibleWith("image/svg+xml"));
        }
    }

    @Test
    void stylesheetVersionTracksContent(@Autowired ResourceUrlProvider urls) throws Exception {
        Path directory = new ClassPathResource("static/css/").getFile().toPath();
        Path file = Files.createTempFile(directory, "version-test", ".css");
        String path = "/css/" + file.getFileName();
        try {
            Files.writeString(file, "body { color: teal; }");
            String original = urls.getForLookupPath(path);
            assertThat(original).isNotNull().isNotEqualTo(path);
            Files.writeString(file, "body { color: teal; }");
            assertThat(urls.getForLookupPath(path)).isEqualTo(original);

            Files.writeString(file, "body { color: blue; }");
            assertThat(urls.getForLookupPath(path)).isNotNull().isNotIn(path, original);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void homepageIntroducesJoeAndLinksToHisWork(@Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andReturn().getResponse().getContentAsString();
        assertThat(html).containsOnlyOnce("<h1").contains("id=\"projects\"");
        String hero = html.substring(html.indexOf("<section"), html.indexOf("</section>"));
        assertThat(hero).contains("Hi, I’m <span>Joe Gallego</span>", "Full-stack software engineer",
                "web apps, APIs and cloud automation", "href=\"/#projects\"", "Explore My Work",
                "href=\"https://github.com/gojoego\"", "href=\"https://www.linkedin.com/in/gallegojoe\"");
    }

    @ParameterizedTest
    @CsvSource({
            "The Moriah Project, write tributes, PostgreSQL, /projects/moriah, https://www.moriahproject.org",
            "Painting Gallery, update paintings, Neon, /projects/painting-gallery, https://dianagallego.com",
            "Automated Bill Pay, routes bills for approval, Stagehand,,"
    })
    void homepageFeaturesVerifiedProjects(String title, String description, String technology,
                                          String caseStudy, String site, @Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get("/")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(html).contains("Featured Projects");
        var cards = Pattern.compile("(?s)<article .*?</article>").matcher(html).results()
                .map(match -> match.group()).toList();
        assertThat(cards).hasSize(3).filteredOn(card -> card.contains(">" + title + "</h3>"))
                .singleElement().satisfies(card -> {
                    assertThat(card).contains(description, "class=\"badge rounded-pill\">" + technology + "</li>");
                    if (caseStudy == null) {
                        assertThat(card).doesNotContain("<a ");
                    } else {
                        assertThat(card).contains("href=\"" + caseStudy + "\"", "href=\"" + site + "\"");
                    }
                });
    }

    @ParameterizedTest
    @CsvSource({"/, Home", "/about, About", "/projects/moriah,", "/projects/painting-gallery,"})
    void primaryNavigationIdentifiesOnlyCurrentDestinations(String path, String current, @Autowired MockMvc mvc)
            throws Exception {
        String html = mvc.perform(get(path)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(html).contains("href=\"#main-content\"", "<main id=\"main-content\" tabindex=\"-1\"")
                .containsOnlyOnce("<nav aria-label=\"Primary\"");
        String nav = html.substring(html.indexOf("<nav aria-label=\"Primary\""), html.indexOf("</nav>"));
        assertThat(nav).contains("navbar-expand-md", "href=\"/\">Joe Gallego</a>",
                        "data-bs-toggle=\"collapse\"", "data-bs-target=\"#primary-menu\"",
                        "aria-controls=\"primary-menu\"", "aria-label=\"Toggle navigation\"",
                        "aria-expanded=\"false\"", "class=\"collapse navbar-collapse\" id=\"primary-menu\"")
                .containsPattern("href=\"/\"[^>]*>Home</a>")
                .containsPattern("href=\"/about\"[^>]*>About</a>")
                .doesNotContain("href=\"/projects\"", "href=\"/resume\"", "href=\"/contact\"");
        if (current == null) {
            assertThat(nav).doesNotContain("aria-current=");
        } else {
            assertThat(nav).containsOnlyOnce("aria-current=").contains("aria-current=\"page\">" + current + "</a>");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/about", "/projects/moriah", "/projects/painting-gallery"})
    void footerShowsCurrentYearAndProfiles(String path, @Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get(path)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(html).containsOnlyOnce("<footer");
        assertThat(html.substring(html.indexOf("<footer"), html.indexOf("</footer>")))
                .contains("© " + Year.now() + " Joe Gallego",
                        "href=\"https://github.com/gojoego\">GitHub</a>",
                        "href=\"https://www.linkedin.com/in/gallegojoe\">LinkedIn</a>");
    }

    @Test
    void homepageIncludesMetadataAndSharedLayout(@Autowired MockMvc mvc) throws Exception {
        String html = mvc.perform(get("/")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String title = "Joe Gallego | Full-Stack Software Engineer";
        String description = "Joe Gallego builds full-stack web applications";
        assertThat(html).contains("<title>" + title + "</title>", "name=\"description\" content=\"" + description,
                "property=\"og:title\" content=\"" + title + "\"", "property=\"og:description\" content=\"" + description,
                "property=\"og:type\" content=\"website\"", "<nav aria-label=\"Primary\"", "<footer");
    }

    @Test
    void aboutRendersProfessionalBackgroundAndMetadata(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(view().name("about"))
                .andExpect(content().string(containsString("<title>About Joe Gallego | Software Engineer</title>")))
                .andExpect(content().string(containsString("name=\"description\" content=\"Joe Gallego shares")))
                .andExpect(content().string(containsString("property=\"og:title\" content=\"About Joe Gallego")))
                .andExpect(content().string(containsString("property=\"og:description\" content=\"Joe Gallego shares")))
                .andExpect(content().string(containsString("Building thoughtful software with purpose.")))
                .andExpect(content().string(containsString("I’m Joe Gallego, a software engineer.")))
                .andExpect(content().string(containsString("<h2>Professional journey</h2>")))
                .andExpect(content().string(containsString("social work")))
                .andExpect(content().string(containsString("<h2>Engineering experience</h2>")))
                .andExpect(content().string(containsString("<h2>Technical toolkit</h2>")))
                .andExpect(content().string(containsString("<dt>Languages</dt>")))
                .andExpect(content().string(containsString("<h2>Engineering philosophy</h2>")));
    }

    @Test
    void aboutIncludesNavigationContactLinksAndFooter(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<nav aria-label=\"Primary\"")))
                .andExpect(content().string(containsString("href=\"/\"")))
                .andExpect(content().string(containsString("Back to home")))
                .andExpect(content().string(containsString("href=\"/projects/moriah\"")))
                .andExpect(content().string(containsString("href=\"/projects/painting-gallery\"")))
                .andExpect(content().string(containsString("<h2>Get in touch</h2>")))
                .andExpect(content().string(containsString("href=\"https://www.linkedin.com/in/gallegojoe\">LinkedIn</a>")))
                .andExpect(content().string(containsString("href=\"https://github.com/gojoego\">GitHub</a>")))
                .andExpect(content().string(containsString("<footer")));
    }

    @Test
    void moriahCaseStudyRenders(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/projects/moriah"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/moriah"))
                .andExpect(content().string(containsString("<title>The Moriah Project | Case Study | Joe Gallego</title>")))
                .andExpect(content().string(containsString("A community-centered platform created to support people navigating suicide loss")))
                .andExpect(content().string(containsString("<h2>Project overview</h2>")))
                .andExpect(content().string(containsString("<h2>Technical architecture</h2>")))
                .andExpect(content().string(containsString("<h2>Engineering challenges</h2>")))
                .andExpect(content().string(containsString("<h2>Demonstration</h2>")))
                .andExpect(content().string(containsString("<h2>Lessons and future improvements</h2>")));
    }

    @Test
    void moriahCaseStudyIncludesNavigationAndFooter(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/projects/moriah"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/about\"")))
                .andExpect(content().string(containsString("<nav aria-label=\"Primary\"")))
                .andExpect(content().string(containsString("href=\"/\"")))
                .andExpect(content().string(containsString("href=\"/#projects\"")))
                .andExpect(content().string(containsString("Back to selected work")))
                .andExpect(content().string(containsString("href=\"https://www.moriahproject.org\"")))
                .andExpect(content().string(containsString("<footer")))
                .andExpect(content().string(containsString("href=\"https://github.com/gojoego\"")));
    }

    @Test
    void paintingGalleryCaseStudyRenders(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/projects/painting-gallery"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/painting-gallery"))
                .andExpect(content().string(containsString("<title>Painting Gallery | Case Study | Joe Gallego</title>")))
                .andExpect(content().string(containsString("A digital gallery and portfolio platform designed to showcase artwork"
                        + " and provide an accessible browsing experience for an independent artist.")))
                .andExpect(content().string(containsString("<h2>Project overview</h2>")))
                .andExpect(content().string(containsString("<h2>Technical architecture</h2>")))
                .andExpect(content().string(containsString("<h2>Engineering challenges</h2>")))
                .andExpect(content().string(containsString("<h2>Demonstration</h2>")))
                .andExpect(content().string(containsString("<h2>Lessons and future improvements</h2>")));
    }

    @Test
    void paintingGalleryCaseStudyIncludesNavigationAndFooter(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/projects/painting-gallery"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/about\"")))
                .andExpect(content().string(containsString("<nav aria-label=\"Primary\"")))
                .andExpect(content().string(containsString("href=\"/\"")))
                .andExpect(content().string(containsString("href=\"/#projects\"")))
                .andExpect(content().string(containsString("Back to selected work")))
                .andExpect(content().string(containsString("href=\"https://dianagallego.com\"")))
                .andExpect(content().string(containsString("<footer")))
                .andExpect(content().string(containsString("href=\"https://github.com/gojoego\"")));
    }

    @Test
    void healthReportsUp(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("UP"));
    }
}
