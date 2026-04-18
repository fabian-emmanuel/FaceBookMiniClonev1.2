package com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.ResourceNotFoundException;
import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.PostRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.PostService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostServiceImplementation implements PostService {

    private static final Logger log = LoggerFactory.getLogger(PostServiceImplementation.class);

    private final PostRepository postRepository;

    @Override
    public void createPost(Post post, User user) {
        post.setUser(user);
        postRepository.save(post);
        log.debug("Created post for user {}", user.getId());
    }

    @Override
    public Page<Post> getAllPost(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    @Override
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post " + id + " not found"));
    }

    @Override
    public void deletePost(Long postId, User requester) {
        Post post = getPostById(postId);
        assertOwnership(post, requester);
        postRepository.delete(post);
        log.debug("Deleted post {}", postId);
    }

    @Override
    public void updatePost(Post post, long id, User requester) {
        Post existing = getPostById(id);
        assertOwnership(existing, requester);
        existing.setPostMessage(post.getPostMessage());
        postRepository.save(existing);
        log.debug("Updated post {}", id);
    }

    private void assertOwnership(Post post, User requester) {
        if (requester == null || post.getUser() == null
                || !post.getUser().getId().equals(requester.getId())) {
            throw new UnauthorizedException("You are not allowed to modify this post");
        }
    }
}
