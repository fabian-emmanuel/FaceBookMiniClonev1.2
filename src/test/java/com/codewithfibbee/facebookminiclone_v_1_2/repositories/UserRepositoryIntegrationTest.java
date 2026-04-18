package com.codewithfibbee.facebookminiclone_v_1_2.repositories;

import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase
@ActiveProfiles("test")
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindByEmail_roundTrips() {
        User user = new User();
        user.setFirstName("Ada");
        user.setLastName("Lovelace");
        user.setEmail("ada@example.com");
        user.setPassword("hashed-password-value");

        userRepository.save(user);

        User found = userRepository.findByEmail("ada@example.com");
        assertThat(found).isNotNull();
        assertThat(found.getFirstName()).isEqualTo("Ada");
        assertThat(found.getId()).isNotNull();
    }

    @Test
    void findByEmail_returnsNull_whenMissing() {
        assertThat(userRepository.findByEmail("missing@example.com")).isNull();
    }
}
