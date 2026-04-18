package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.ResourceNotFoundException;
import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.PostRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation.PostServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceImplementationTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostServiceImplementation service;

    private User owner;
    private User intruder;
    private Post post;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        intruder = new User();
        intruder.setId(2L);
        post = new Post();
        post.setId(10L);
        post.setUser(owner);
        post.setPostMessage("hi");
    }

    @Test
    void deletePost_throwsUnauthorized_whenNotOwner() {
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> service.deletePost(10L, intruder))
                .isInstanceOf(UnauthorizedException.class);
        verify(postRepository, never()).delete(post);
    }

    @Test
    void deletePost_deletes_whenOwner() {
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));

        service.deletePost(10L, owner);

        verify(postRepository).delete(post);
    }

    @Test
    void updatePost_throwsUnauthorized_whenNotOwner() {
        Post incoming = new Post();
        incoming.setPostMessage("new");
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> service.updatePost(incoming, 10L, intruder))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void updatePost_updates_whenOwner() {
        Post incoming = new Post();
        incoming.setPostMessage("new message");
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));

        service.updatePost(incoming, 10L, owner);

        assertThat(post.getPostMessage()).isEqualTo("new message");
        verify(postRepository).save(post);
    }

    @Test
    void getPostById_throwsNotFound_whenMissing() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPostById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
