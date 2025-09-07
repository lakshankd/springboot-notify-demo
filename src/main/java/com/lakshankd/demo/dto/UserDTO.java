package com.lakshankd.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserDTO {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(?:\\+?94|0)?[1-9]\\d{8}$", message = "Invalid Sri Lankan phone number")
    private String phoneNumber;

    @NotNull(message = "SMS consent is required")
    private Boolean consentForSms;

}
