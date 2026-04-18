package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.models.LikesForPost;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.LikesForPostRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation.LikesForPostServiceImplementation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LikesForPostServiceImplementationTest {

    @Mock
    private LikesForPostRepository repo;

    @InjectMocks
    private LikesForPostServiceImplementation service;

    @Test
    void getLikes_delegatesToRepository() {
        User user = new User();
        Post post = new Post();
        LikesForPost input = new LikesForPost();
        input.setUser(user);
        input.setPost(post);
        LikesForPost stored = new LikesForPost();
        when(repo.findByUserAndPost(user, post)).thenReturn(stored);

        assertThat(service.getLikes(input)).isSameAs(stored);
    }

    @Test
    void addLike_saves() {
        LikesForPost like = new LikesForPost();
        service.addLike(like);
        verify(repo).save(like);
    }

    @Test
    void deleteLike_deletes() {
        LikesForPost like = new LikesForPost();
        service.deleteLike(like);
        verify(repo).delete(like);
    }
}
