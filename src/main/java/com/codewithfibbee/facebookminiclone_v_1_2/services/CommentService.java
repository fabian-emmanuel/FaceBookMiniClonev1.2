package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;

public interface CommentService {
    void createComment(Comment comment);
    Comment getCommentById(Long id);
    void updateComment(Comment comment, Long id, User requester);
    void deleteComment(Long commentId, User requester);
}
