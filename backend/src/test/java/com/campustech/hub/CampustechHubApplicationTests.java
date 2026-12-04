package com.campustech.hub;

import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=${CAMPUS_TEST_DB_URL:jdbc:h2:mem:campus-login}",
        "spring.datasource.username=${CAMPUS_TEST_DB_USER:sa}",
        "spring.datasource.password=${CAMPUS_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.application.name=campustech-hub",
        "app.jwt.secret=campustech-test-signing-key-only-for-tests",
        "app.admin.username=CampusTech Admin",
        "app.admin.email=admin@campustech.edu",
        "app.admin.password=CampusTestPassword!"
})
@AutoConfigureMockMvc
class CampustechHubApplicationTests {
    private static final String ADMIN_EMAIL = "admin@campustech.edu";
    private static final String ADMIN_PASSWORD = "CampusTestPassword!";
    private static final String STUDENT_PASSWORD = "StudentTestPassword!";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private UserRepository users;
    @Autowired private WorkshopRepository workshops;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtEncoder jwtEncoder;

    @Test
    void initialAdminSignsInWithTheFrontendContract() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .servletPath("/api/auth/login")
                        .header("Authorization", "Bearer stale-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("ADMIN@campustech.edu", ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.name").value("CampusTech Admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());

        String storedPassword = users.findByEmailIgnoreCase(ADMIN_EMAIL).orElseThrow().getPassword();
        assertThat(storedPassword).isNotEqualTo(ADMIN_PASSWORD);
        assertThat(passwordEncoder.matches(ADMIN_PASSWORD, storedPassword)).isTrue();
    }

    @Test
    void rejectsInvalidCredentialsAndExpiredTokens() throws Exception {
        for (String email : new String[]{ADMIN_EMAIL, "unknown@campustech.edu"}) {
            mvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(credentials(email, "wrong-password")))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Invalid email or password"));
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        User admin = users.findByEmailIgnoreCase(ADMIN_EMAIL).orElseThrow();
        Instant now = Instant.now();
        JwtClaimsSet expiredClaims = JwtClaimsSet.builder()
                .issuer("campustech-hub")
                .subject(admin.getId().toString())
                .issuedAt(now.minusSeconds(60))
                .expiresAt(now.minusSeconds(10))
                .build();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), expiredClaims)).getTokenValue();

        String valid = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        int signatureStart = valid.lastIndexOf('.') + 1;
        char different = valid.charAt(signatureStart) == 'A' ? 'B' : 'A';
        String invalidSignature = valid.substring(0, signatureStart) + different + valid.substring(signatureStart + 1);

        for (String token : new String[]{expired, invalidSignature, "invalid-token"}) {
            mvc.perform(get("/api/enrollments/my").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Invalid or expired token"))
                    .andExpect(jsonPath("$.path").value("/api/enrollments/my"));
        }
    }

    @Test
    void enforcesRolesAndUsesTheSignedInAccountForEnrollment() throws Exception {
        String admin = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        String studentEmail = "student@campustech.edu";
        String registration = json.writeValueAsString(Map.of(
                "name", "Student Example", "email", studentEmail, "role", "USER", "password", STUDENT_PASSWORD));

        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication is required to access this resource"))
                .andExpect(jsonPath("$.path").value("/api/users"));
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isConflict());

        String student = login(studentEmail, STUDENT_PASSWORD);
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + student)
                        .contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.path").value("/api/users"));
        // Ruta protegida por URL en SecurityConfig (no por @PreAuthorize): la responde el AccessDeniedHandler.
        mvc.perform(post("/api/workshops").header("Authorization", "Bearer " + student)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.path").value("/api/workshops"));

        String workshop = "/api/workshops/" + createWorkshop();
        mvc.perform(post(workshop + "/enroll").header("Authorization", "Bearer " + admin))
                .andExpect(status().isForbidden());
        mvc.perform(post(workshop + "/enroll").header("Authorization", "Bearer " + student))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/enrollments/my").header("Authorization", "Bearer " + student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].workshopTitle").value("Campus login test"));
        mvc.perform(get(workshop + "/enrollments").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("Student Example"));
        mvc.perform(delete(workshop + "/enroll").header("Authorization", "Bearer " + student))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/enrollments/my").header("Authorization", "Bearer " + student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void exposesSwaggerAndAcceptsTheFrontendPreflight() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "http://127.0.0.1:5500")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"));
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(credentials(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("token").asString();
    }

    private String credentials(String email, String password) {
        return json.writeValueAsString(Map.of("email", email, "password", password));
    }

    private Long createWorkshop() {
        Workshop workshop = new Workshop();
        workshop.setTitle("Campus login test");
        workshop.setDescription("Authentication and enrollment integration");
        workshop.setMentorName("Mentor Example");
        workshop.setCategory("Spring Boot");
        workshop.setDateTime(LocalDateTime.now().plusDays(1));
        workshop.setMaxCapacity(1);
        workshop.setStatus(WorkshopStatus.SCHEDULED);
        return workshops.saveAndFlush(workshop).getId();
    }
}
