package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.config.SecurityConfig;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.CommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.LikesForPostService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.PostService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;
    @MockBean
    private CommentService commentService;
    @MockBean
    private LikesForPostService likesForPostService;

    private HttpSession loggedInSession() {
        MockHttpSession session = new MockHttpSession();
        User user = new User();
        user.setId(42L);
        user.setEmail("test@example.com");
        user.setFirstName("Test");
        user.setLastName("User");
        session.setAttribute("user", user);
        return session;
    }

    @Test
    void home_redirects_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void home_rendersPage_whenLoggedIn() throws Exception {
        Page<Post> empty = new PageImpl<>(List.of());
        when(postService.getAllPost(any(Pageable.class))).thenReturn(empty);

        mockMvc.perform(get("/home").session((MockHttpSession) loggedInSession()))
                .andExpect(status().isOk());
    }

    @Test
    void newPost_createsAndRedirects() throws Exception {
        mockMvc.perform(post("/post")
                        .session((MockHttpSession) loggedInSession())
                        .with(csrf())
                        .param("postMessage", "Hello world"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));

        verify(postService).createPost(any(Post.class), any(User.class));
    }

    @Test
    void newPost_skipsService_whenEmptyMessage() throws Exception {
        mockMvc.perform(post("/post")
                        .session((MockHttpSession) loggedInSession())
                        .with(csrf())
                        .param("postMessage", ""))
                .andExpect(status().is3xxRedirection());

        verify(postService, never()).createPost(any(Post.class), any(User.class));
    }

    @Test
    void deletePost_invokesService() throws Exception {
        mockMvc.perform(post("/delete/7")
                        .session((MockHttpSession) loggedInSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        verify(postService).deletePost(eq(7L), any(User.class));
    }

    @Test
    void anonymous_cannotDeletePost() throws Exception {
        mockMvc.perform(post("/delete/7").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(postService, never()).deletePost(any(Long.class), any(User.class));
    }
}
