package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.LikesForComment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.LikesForCommentRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation.LikesForCommentServiceImplementation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LikesForCommentServiceImplementationTest {

    @Mock
    private LikesForCommentRepository repo;

    @InjectMocks
    private LikesForCommentServiceImplementation service;

    @Test
    void getLikes_delegatesToRepository() {
        User user = new User();
        Comment comment = new Comment();
        LikesForComment input = new LikesForComment();
        input.setUser(user);
        input.setComment(comment);
        LikesForComment stored = new LikesForComment();
        when(repo.findByUserAndComment(user, comment)).thenReturn(stored);

        assertThat(service.getLikes(input)).isSameAs(stored);
    }

    @Test
    void addLike_saves() {
        LikesForComment like = new LikesForComment();
        service.addLike(like);
        verify(repo).save(like);
    }

    @Test
    void deleteLike_deletes() {
        LikesForComment like = new LikesForComment();
        service.deleteLike(like);
        verify(repo).delete(like);
    }
}
