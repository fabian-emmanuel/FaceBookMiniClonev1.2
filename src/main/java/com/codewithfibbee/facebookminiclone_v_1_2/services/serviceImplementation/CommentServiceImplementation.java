package com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.ResourceNotFoundException;
import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.CommentRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImplementation implements CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentServiceImplementation.class);

    private final CommentRepository commentRepository;

    @Override
    public void createComment(Comment comment) {
        commentRepository.save(comment);
        log.debug("Created comment for post {}", comment.getPost() != null ? comment.getPost().getId() : null);
    }

    @Override
    public Comment getCommentById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment " + id + " not found"));
    }

    @Override
    public void updateComment(Comment comment, Long id, User requester) {
        Comment existing = getCommentById(id);
        assertOwnership(existing, requester);
        existing.setCommentMessage(comment.getCommentMessage());
        commentRepository.save(existing);
    }

    @Override
    public void deleteComment(Long commentId, User requester) {
        Comment comment = getCommentById(commentId);
        assertOwnership(comment, requester);
        commentRepository.delete(comment);
    }

    private void assertOwnership(Comment comment, User requester) {
        if (requester == null || comment.getUser() == null
                || !comment.getUser().getId().equals(requester.getId())) {
            throw new UnauthorizedException("You are not allowed to modify this comment");
        }
    }
}
