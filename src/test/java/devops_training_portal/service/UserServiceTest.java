package devops_training_portal.service;

import devops_training_portal.entity.User;
import devops_training_portal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * The repository is mocked so these tests run without a database connection.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setFullname("Pawan");
        sampleUser.setEmail("pawan@test.com");
        sampleUser.setPassword("password123");
        sampleUser.setMobile("9876543210");
        sampleUser.setExperience("4 Years");
        sampleUser.setCompany("TCS");
        sampleUser.setCity("Nagpur");
    }

    @Test
    void registerUser_setsRegistrationDate_whenNotAlreadySet() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.registerUser(sampleUser);

        assertThat(saved.getRegistrationDate()).isNotNull();
        verify(userRepository, times(1)).save(sampleUser);
    }

    @Test
    void registerUser_doesNotOverwriteRegistrationDate_whenAlreadySet() {
        LocalDateTime fixedDate = LocalDateTime.of(2025, 1, 1, 10, 0);
        sampleUser.setRegistrationDate(fixedDate);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.registerUser(sampleUser);

        assertThat(saved.getRegistrationDate()).isEqualTo(fixedDate);
    }

    @Test
    void loginUser_returnsUser_whenCredentialsMatch() {
        when(userRepository.findByEmailAndPassword("pawan@test.com", "password123"))
                .thenReturn(Optional.of(sampleUser));

        User result = userService.loginUser("pawan@test.com", "password123");

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("pawan@test.com");
    }

    @Test
    void loginUser_returnsNull_whenCredentialsDoNotMatch() {
        when(userRepository.findByEmailAndPassword("wrong@test.com", "wrongpass"))
                .thenReturn(Optional.empty());

        User result = userService.loginUser("wrong@test.com", "wrongpass");

        assertThat(result).isNull();
    }
}
