package com.example.mofawid.services.ServicesImpl;

import com.example.mofawid.DTO.UserDTO.PasswordChangeDTO;
import com.example.mofawid.DTO.UserDTO.ProfileUpdateDTO;
import com.example.mofawid.exceptions.BadRequestException;
import com.example.mofawid.mapper.UserMapper;
import com.example.mofawid.models.User;
import com.example.mofawid.repositories.UserRepo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// tests of "my profile" (UserServiceImpl.updateMyProfile / changeMyPassword)
@ExtendWith(MockitoExtension.class)
class UserProfileTest {

    @Mock UserRepo userRepository;
    @Mock UserMapper userMapper;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks
    UserServiceImpl userService;

    private final User me = new User();

    @BeforeEach
    void loginAsCollaborateur() {
        me.setId(UUID.randomUUID());
        me.setUsername("collab.test");
        me.setEmail("collab.test@example.com");
        me.setPassword("hash-of-old-password");

        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("collab.test", null)
        );
        when(userRepository.findByUsername("collab.test"))
                .thenReturn(Optional.of(me));
    }

    @AfterEach
    void logout() {
        SecurityContextHolder.clearContext();
    }

    private ProfileUpdateDTO profile(String email) {
        ProfileUpdateDTO dto = new ProfileUpdateDTO();
        dto.setEmail(email);
        dto.setNom("Test");
        dto.setPrenom("Sara");
        dto.setPhone("+212 6 00 00 00 00");
        return dto;
    }

    @Test
    void refusesAnEmailAlreadyUsedByAnotherUser() {
        User other = new User();
        other.setId(UUID.randomUUID());
        when(userRepository.findByEmail("taken@example.com"))
                .thenReturn(Optional.of(other));

        assertThrows(BadRequestException.class,
                () -> userService.updateMyProfile(profile("taken@example.com")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void savesTheProfileWhenKeepingTheSameEmail() {
        when(userRepository.findByEmail("collab.test@example.com"))
                .thenReturn(Optional.of(me));
        when(userRepository.save(me)).thenReturn(me);

        userService.updateMyProfile(profile("collab.test@example.com"));

        assertEquals("Sara", me.getPrenom());
        assertEquals("Test", me.getNom());
        assertEquals("+212 6 00 00 00 00", me.getPhone());
        // the username is not part of the profile update
        assertEquals("collab.test", me.getUsername());
        verify(userRepository).save(me);
    }

    @Test
    void refusesAWrongCurrentPassword() {
        PasswordChangeDTO dto = new PasswordChangeDTO();
        dto.setCurrentPassword("wrong");
        dto.setNewPassword("NewPass@2026");
        when(passwordEncoder.matches("wrong", "hash-of-old-password")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> userService.changeMyPassword(dto));

        assertEquals("hash-of-old-password", me.getPassword());
        verify(userRepository, never()).save(any());
    }

    @Test
    void savesTheNewPasswordEncoded() {
        PasswordChangeDTO dto = new PasswordChangeDTO();
        dto.setCurrentPassword("OldPass@2026");
        dto.setNewPassword("NewPass@2026");
        when(passwordEncoder.matches("OldPass@2026", "hash-of-old-password")).thenReturn(true);
        when(passwordEncoder.matches("NewPass@2026", "hash-of-old-password")).thenReturn(false);
        when(passwordEncoder.encode("NewPass@2026")).thenReturn("hash-of-new-password");

        userService.changeMyPassword(dto);

        assertEquals("hash-of-new-password", me.getPassword());
        verify(userRepository).save(me);
    }
}
