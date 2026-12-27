package com.example.library;

import com.example.library.model.Role;
import com.example.library.model.User;
import com.example.library.repository.EmailVerificationTokenRepository;
import com.example.library.repository.SubscriptionRepository;
import com.example.library.repository.UserRepository;
import com.example.library.security.TokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTests {
    private static final String PASSWORD = "correct-horse";

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired SubscriptionRepository subscriptions;
    @Autowired TokenService tokens;
    @Autowired JwtEncoder jwtEncoder;
    @Autowired EmailVerificationTokenRepository verificationTokens;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean JavaMailSender mailSender;

    @TestConfiguration
    static class SyncMail {
        @Bean
        TaskExecutor taskExecutor() {
            return new SyncTaskExecutor();
        }
    }

    @BeforeEach
    void setUp() {
        subscriptions.deleteAll();
        users.deleteAll();
    }

    @Test
    void registersUserWithHashedPasswordAndUserRole() throws Exception {
        register("Anna@example.com", PASSWORD).andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("anna@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User saved = users.findByEmail("anna@example.com").orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$2").doesNotContain(PASSWORD);
        assertThat(saved.getRole()).isEqualTo(Role.USER);

        register("anna@example.com", PASSWORD).andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidRegistration() throws Exception {
        register("nope", PASSWORD).andExpect(status().isBadRequest());
        register("anna@example.com", "short").andExpect(status().isBadRequest());
        register("anna@example.com", "\u0105".repeat(37)).andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsWorkingToken() throws Exception {
        register("anna@example.com", PASSWORD);
        confirm(lastMailedToken()).andExpect(status().isOk());
        String body = login("Anna@example.com", PASSWORD).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // 400, a nie 401: token zostal przyjety, a odrzucona jest dopiero pusta subskrypcja
        emptySubscription(JsonPath.read(body, "$.accessToken")).andExpect(status().isBadRequest());
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() throws Exception {
        register("anna@example.com", PASSWORD);
        String wrongPassword = login("anna@example.com", "wrong-password").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = login("nobody@example.com", PASSWORD).andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        assertThat(wrongPassword).isNotEmpty().isEqualTo(unknownEmail);
    }

    @Test
    void mailsConfirmationLinkToRegisteredAddress() throws Exception {
        register("anna@example.com", PASSWORD);

        SimpleMailMessage mail = lastMail();
        assertThat(mail.getTo()).containsExactly("anna@example.com");
        assertThat(mail.getText()).contains("http://localhost:8080/api/auth/confirm?token=");
        assertThat(verificationTokens.findAll()).singleElement()
                .satisfies(t -> assertThat(mail.getText()).doesNotContain(t.getTokenHash()));
    }

    @Test
    void cannotLogInBeforeConfirmation() throws Exception {
        register("anna@example.com", PASSWORD);
        login("anna@example.com", PASSWORD).andExpect(status().isForbidden());
        login("anna@example.com", "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    void confirmationLinkWorksOnce() throws Exception {
        register("anna@example.com", PASSWORD);
        String token = lastMailedToken();
        confirm("made-up").andExpect(status().isBadRequest());
        confirm(token).andExpect(status().isOk());
        confirm(token).andExpect(status().isBadRequest());
    }

    @Test
    void expiredConfirmationLinkIsRejected() throws Exception {
        register("anna@example.com", PASSWORD);
        String token = lastMailedToken();
        jdbc.update("update email_verification_token set expires_at = ?",
                Timestamp.from(Instant.now().minusSeconds(1)));
        confirm(token).andExpect(status().isBadRequest());
        login("anna@example.com", PASSWORD).andExpect(status().isForbidden());
    }

    @Test
    void resendDoesNotRevealWhetherAccountNeedsIt() throws Exception {
        users.save(new User(UUID.randomUUID(), "Jan", "K", "jan@example.com", null, "hash", Role.USER, true));
        resend("jan@example.com").andExpect(status().isAccepted());
        resend("nobody@example.com").andExpect(status().isAccepted());
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void mailFailureDoesNotBreakRegistration() throws Exception {
        doThrow(new MailSendException("smtp down")).when(mailSender).send(any(SimpleMailMessage.class));
        register("anna@example.com", PASSWORD).andExpect(status().isCreated());
        assertThat(users.existsByEmail("anna@example.com")).isTrue();
    }

    @Test
    void rejectsBadTokens() throws Exception {
        register("anna@example.com", PASSWORD);
        User user = users.findByEmail("anna@example.com").orElseThrow();

        String valid = tokens.createToken(user.getId());
        String otherUsersPayload = tokens.createToken(UUID.randomUUID()).split("\\.")[1];
        String[] parts = valid.split("\\.");
        emptySubscription(parts[0] + "." + otherUsersPayload + "." + parts[2]).andExpect(status().isUnauthorized());

        Instant past = Instant.now().minusSeconds(3600);
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().subject(user.getId().toString())
                        .issuedAt(past).expiresAt(past.plusSeconds(60)).build()
        )).getTokenValue();
        emptySubscription(expired).andExpect(status().isUnauthorized());

        users.delete(user);
        emptySubscription(valid).andExpect(status().isUnauthorized());
    }

    private ResultActions register(String email, String password) throws Exception {
        return mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName": "Anna", "lastName": "Nowak", "email": "%s", "city": "Krakow", "password": "%s", "role": "ADMIN"}
                """.formatted(email, password)));
    }

    private ResultActions confirm(String token) throws Exception {
        return mvc.perform(get("/api/auth/confirm").param("token", token));
    }

    private ResultActions resend(String email) throws Exception {
        return mvc.perform(post("/api/auth/resend-confirmation").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\"}".formatted(email)));
    }

    private SimpleMailMessage lastMail() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, atLeastOnce()).send(captor.capture());
        return captor.getValue();
    }

    private String lastMailedToken() {
        return lastMail().getText().split("token=")[1].split("\\s")[0];
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email": "%s", "password": "%s"}
                """.formatted(email, password)));
    }

    private ResultActions emptySubscription(String token) throws Exception {
        return mvc.perform(post("/api/subscriptions").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{}"));
    }
}
