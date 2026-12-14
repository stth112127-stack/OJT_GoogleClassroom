package com.spring.dto;

import java.io.Serializable;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;

    @NotBlank(message = "{error.fullName.required}")
    @Size(min = 2, max = 100,
          message = "{error.fullName.size}")
    private String fullName;

    @NotBlank(message = "{error.email.required}")
    @Email(message = "{error.email.invalid}")
    @Size(max = 100, message = "{error.email.size}")
    private String email;

    @NotBlank(message = "{error.password.required}")
    @Size(min = 8, max = 100,
          message = "{error.password.size}")
    private String password;

    private String profilePicture;

    private boolean notificationEnabled = true;
}