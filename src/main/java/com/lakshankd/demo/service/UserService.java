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
    private final SmsSender smsSender;

    public UserDTO createUser(UserDTO userDTO) {
        try {
            if (!userDTO.getConsentForSms()) {
                logger.info("SMS consent not given for user: {}", userDTO.getFirstName());
            }

            // Normalize and validate phone
            String normalizedPhone = userDTO.getPhoneNumber().replaceAll("[^0-9]", "");
            if (normalizedPhone.startsWith("0")) {
                normalizedPhone = "94" + normalizedPhone.substring(1);
            }
            if (!normalizedPhone.matches("^94[0-9]{9}$")) {
                throw new UserCreationException("Invalid phone number format. Must be in 94XXXXXXXXX format.");
            }

            User user = new User();
            user.setFirstName(userDTO.getFirstName());
            user.setLastName(userDTO.getLastName());
            user.setPhoneNumber(normalizedPhone);
            user.setConsentForSms(userDTO.getConsentForSms());

            User savedUser = userRepository.save(user);

            if (userDTO.getConsentForSms()) {
                smsSender.sendWelcomeSms(savedUser.getPhoneNumber());
            }

            UserDTO responseDTO = new UserDTO();
            responseDTO.setFirstName(savedUser.getFirstName());
            responseDTO.setLastName(savedUser.getLastName());
            responseDTO.setPhoneNumber(savedUser.getPhoneNumber());
            responseDTO.setConsentForSms(savedUser.getConsentForSms());

            return responseDTO;
        } catch (Exception e) {
            logger.error("Error during user creation: {}", e.getMessage(), e);
            throw new UserCreationException("Failed to create user: " + e.getMessage());
        }
    }
}
