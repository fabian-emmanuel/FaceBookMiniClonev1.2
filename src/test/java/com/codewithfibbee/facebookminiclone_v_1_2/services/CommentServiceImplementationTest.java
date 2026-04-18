package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.CommentRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation.CommentServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplementationTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentServiceImplementation service;

    private User owner;
    private User intruder;
    private Comment comment;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        intruder = new User();
        intruder.setId(2L);
        comment = new Comment();
        comment.setId(5L);
        comment.setUser(owner);
        comment.setCommentMessage("hi");
    }

    @Test
    void deleteComment_rejectsNonOwner() {
        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> service.deleteComment(5L, intruder))
                .isInstanceOf(UnauthorizedException.class);
        verify(commentRepository, never()).delete(comment);
    }

    @Test
    void deleteComment_allowsOwner() {
        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        service.deleteComment(5L, owner);

        verify(commentRepository).delete(comment);
    }
}
