package com.codewithfibbee.facebookminiclone_v_1_2.repositories;

import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase
@ActiveProfiles("test")
class PostRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    void pagedQuery_returnsPostsInExpectedOrder() {
        User user = new User();
        user.setFirstName("Grace");
        user.setLastName("Hopper");
        user.setEmail("grace@example.com");
        user.setPassword("hashed-password-value");
        userRepository.save(user);

        for (int i = 0; i < 25; i++) {
            Post post = new Post();
            post.setPostMessage("Post " + i);
            post.setUser(user);
            postRepository.save(post);
        }

        Page<Post> firstPage = postRepository.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")));

        assertThat(firstPage.getTotalElements()).isEqualTo(25);
        assertThat(firstPage.getContent()).hasSize(10);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
    }

    @Test
    void timestampsAreSetOnSave() {
        User user = new User();
        user.setFirstName("Ken");
        user.setLastName("Thompson");
        user.setEmail("ken@example.com");
        user.setPassword("hashed-password-value");
        userRepository.save(user);

        Post post = new Post();
        post.setPostMessage("First post");
        post.setUser(user);
        Post saved = postRepository.save(post);

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }
}
