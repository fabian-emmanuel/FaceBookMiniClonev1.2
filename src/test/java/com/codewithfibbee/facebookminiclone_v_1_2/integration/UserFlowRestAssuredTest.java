package com.codewithfibbee.facebookminiclone_v_1_2.integration;

import com.codewithfibbee.facebookminiclone_v_1_2.repositories.CommentRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.LikesForCommentRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.LikesForPostRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.PostRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.UserRepository;
import io.restassured.RestAssured;
import io.restassured.filter.session.SessionFilter;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("End-to-end user flow (REST Assured)")
class UserFlowRestAssuredTest {

    @LocalServerPort
    private int port;

    @Autowired private UserRepository userRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private LikesForPostRepository likesForPostRepository;
    @Autowired private LikesForCommentRepository likesForCommentRepository;

    @BeforeEach
    void resetState() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        likesForCommentRepository.deleteAll();
        likesForPostRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Signup then login redirects to /home and establishes session")
    void signupAndLoginFlow() {
        SessionFilter session = new SessionFilter();

        String csrf = fetchCsrf(session, "/");
        assertThat(csrf).isNotBlank();

        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("firstName", "Grace")
                .formParam("lastName", "Hopper")
                .formParam("email", "grace@example.com")
                .formParam("password", "Cobol1952!")
                .formParam("gender", "Female")
                .when().post("/signup")
                .then().statusCode(302).header("Location", containsString("/?registered"));

        assertThat(userRepository.findByEmail("grace@example.com")).isNotNull();

        csrf = fetchCsrf(session, "/");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("email", "grace@example.com")
                .formParam("password", "Cobol1952!")
                .when().post("/")
                .then().statusCode(302).header("Location", endsWith("/home"));

        given()
                .filter(session)
                .when().get("/home")
                .then().statusCode(200)
                .body(containsString("Grace"));
    }

    @Test
    @DisplayName("Invalid credentials are rejected")
    void invalidLoginRejected() {
        SessionFilter session = new SessionFilter();
        String csrf = fetchCsrf(session, "/");

        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("email", "does-not-exist@example.com")
                .formParam("password", "wrongpassword")
                .when().post("/")
                .then().statusCode(200)
                .body(containsString("Invalid email or password"));
    }

    @Test
    @DisplayName("Login request without CSRF token is forbidden")
    void loginWithoutCsrfForbidden() {
        given()
                .redirects().follow(false)
                .formParam("email", "anything@example.com")
                .formParam("password", "password123")
                .when().post("/")
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Unauthenticated home request redirects to login")
    void homeRedirectsToLoginWhenAnonymous() {
        given()
                .redirects().follow(false)
                .when().get("/home")
                .then().statusCode(302).header("Location", endsWith("/"));
    }

    @Test
    @DisplayName("User can create a post, comment on it, and like it")
    void postCommentLikeFlow() {
        SessionFilter session = registerAndLogin("ada@example.com", "Analyticalengine1!");

        String csrf = fetchCsrf(session, "/home");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("postMessage", "Hello analytical engine")
                .when().post("/post")
                .then().statusCode(302).header("Location", endsWith("/home"));

        assertThat(postRepository.count()).isEqualTo(1);
        Long postId = postRepository.findAll().getFirst().getId();

        csrf = fetchCsrf(session, "/home");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("commentMessage", "Impressive computation!")
                .when().post("/create_comment/" + postId)
                .then().statusCode(302).header("Location", endsWith("/home"));

        assertThat(commentRepository.count()).isEqualTo(1);
        Long commentId = commentRepository.findAll().getFirst().getId();

        csrf = fetchCsrf(session, "/home");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .when().post("/likePost/" + postId)
                .then().statusCode(302);
        assertThat(likesForPostRepository.count()).isEqualTo(1);

        csrf = fetchCsrf(session, "/home");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .when().post("/likePost/" + postId)
                .then().statusCode(302);
        assertThat(likesForPostRepository.count()).isZero();

        csrf = fetchCsrf(session, "/home");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .when().post("/likeComment/" + commentId)
                .then().statusCode(302);
        assertThat(likesForCommentRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("A second user cannot delete another user's post")
    void ownershipEnforcedOnDelete() {
        SessionFilter alice = registerAndLogin("alice@example.com", "Alicepass1!");
        String csrf = fetchCsrf(alice, "/home");
        given()
                .filter(alice)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("postMessage", "Alice's post")
                .when().post("/post")
                .then().statusCode(302);

        Long postId = postRepository.findAll().getFirst().getId();

        SessionFilter bob = registerAndLogin("bob@example.com", "Bobpass12!");
        csrf = fetchCsrf(bob, "/home");
        given()
                .filter(bob)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .when().post("/delete/" + postId)
                .then().statusCode(403);

        assertThat(postRepository.findById(postId)).isPresent();
    }

    @Test
    @DisplayName("Logout invalidates the session so /home redirects to login")
    void logoutEndsSession() {
        SessionFilter session = registerAndLogin("carol@example.com", "Carolpass1!");

        given()
                .filter(session)
                .redirects().follow(false)
                .when().get("/logout")
                .then().statusCode(302).header("Location", endsWith("/"));

        given()
                .filter(session)
                .redirects().follow(false)
                .when().get("/home")
                .then().statusCode(302).header("Location", endsWith("/"));
    }

    private SessionFilter registerAndLogin(String email, String password) {
        SessionFilter session = new SessionFilter();

        String csrf = fetchCsrf(session, "/");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("firstName", "Test")
                .formParam("lastName", "User")
                .formParam("email", email)
                .formParam("password", password)
                .formParam("gender", "Female")
                .when().post("/signup")
                .then().statusCode(302);

        csrf = fetchCsrf(session, "/");
        given()
                .filter(session)
                .redirects().follow(false)
                .header("X-XSRF-TOKEN", csrf)
                .cookie("XSRF-TOKEN", csrf)
                .formParam("email", email)
                .formParam("password", password)
                .when().post("/")
                .then().statusCode(302).header("Location", endsWith("/home"));

        return session;
    }

    private String fetchCsrf(SessionFilter session, String path) {
        Response response = given().filter(session).when().get(path);
        String token = response.getCookie("XSRF-TOKEN");
        if (token == null) {
            throw new IllegalStateException("XSRF-TOKEN cookie not present on " + path
                    + " (status " + response.statusCode() + ")");
        }
        return token;
    }
}
