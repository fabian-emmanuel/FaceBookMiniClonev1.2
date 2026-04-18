package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.config.SecurityConfig;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.CommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.LikesForCommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentController.class)
@Import(SecurityConfig.class)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;
    @MockBean
    private CommentService commentService;
    @MockBean
    private LikesForCommentService likeForCommentService;

    private MockHttpSession sessionFor(Long userId) {
        MockHttpSession session = new MockHttpSession();
        User user = new User();
        user.setId(userId);
        user.setEmail("u" + userId + "@example.com");
        session.setAttribute("user", user);
        return session;
    }

    @Test
    void createComment_callsService() throws Exception {
        Post post = new Post();
        post.setId(5L);
        when(postService.getPostById(5L)).thenReturn(post);

        mockMvc.perform(post("/create_comment/5")
                        .session(sessionFor(1L))
                        .with(csrf())
                        .param("commentMessage", "great post"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));

        verify(commentService).createComment(any(Comment.class));
    }

    @Test
    void deleteComment_invokesServiceWithRequester() throws Exception {
        MockHttpSession session = sessionFor(9L);

        mockMvc.perform(post("/deleteComment/3")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        verify(commentService).deleteComment(eq(3L), any(User.class));
    }

    @Test
    void anonymousCannotCreateComment() throws Exception {
        mockMvc.perform(post("/create_comment/5")
                        .with(csrf())
                        .param("commentMessage", "hi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(commentService, never()).createComment(any(Comment.class));
    }
}
