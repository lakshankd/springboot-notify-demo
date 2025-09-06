package com.lakshankd.demo.service;

import com.lakshankd.demo.dto.UserDTO;
import com.lakshankd.demo.entity.User;
import com.lakshankd.demo.exception.UserCreationException;
import com.lakshankd.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final SmsService smsService;

    public UserDTO createUser(UserDTO userDTO) {
        try {
            User user = new User();
            user.setFirstName(userDTO.getFirstName());
            user.setLastName(userDTO.getLastName());
            user.setPhoneNumber(userDTO.getPhoneNumber());

            User savedUser = userRepository.save(user);

            // Send SMS after successful save
            smsService.sendWelcomeSms(savedUser.getPhoneNumber());

            UserDTO responseDTO = new UserDTO();
            responseDTO.setFirstName(savedUser.getFirstName());
            responseDTO.setLastName(savedUser.getLastName());
            responseDTO.setPhoneNumber(savedUser.getPhoneNumber());

            return responseDTO;
        }
        catch (Exception e) {
            logger.error("Error saving user to database: {}", e.getMessage(), e);
            throw new UserCreationException("Failed to create user: " + e.getMessage());
        }
    }
}
