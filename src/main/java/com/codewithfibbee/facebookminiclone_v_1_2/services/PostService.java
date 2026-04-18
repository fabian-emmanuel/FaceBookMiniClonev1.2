package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {
    void createPost(Post post, User user);
    Page<Post> getAllPost(Pageable pageable);
    Post getPostById(Long id);
    void deletePost(Long postId, User requester);
    void updatePost(Post post, long id, User requester);
}
