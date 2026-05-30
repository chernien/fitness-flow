package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.ChangePasswordRequest;
import com.fitness.fitness_app.dto.request.UpdateProfileRequest;
import com.fitness.fitness_app.dto.response.UserResponse;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse getProfile(Long userId) {
        User user = findById(userId);
        return UserResponse.from(user);
    }

    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findById(userId);

        if (request.getFirstName() != null)    user.setFirstName(request.getFirstName());
        if (request.getLastName() != null)     user.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null)  user.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null)       user.setGender(request.getGender());
        if (request.getWeight() != null)       user.setWeight(request.getWeight());
        if (request.getHeight() != null)       user.setHeight(request.getHeight());
        if (request.getProfilePicture() != null) user.setProfilePicture(request.getProfilePicture());

        return UserResponse.from(userRepository.save(user));
    }

    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findById(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public void deleteAccount(Long userId) {
        userRepository.deleteById(userId);
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}
