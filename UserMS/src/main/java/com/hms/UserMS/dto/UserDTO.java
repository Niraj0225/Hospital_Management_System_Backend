package com.hms.UserMS.dto;

import com.hms.UserMS.entity.User;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    @NotBlank(message = "Name is mandatory")
    private String name;
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;
    @NotBlank(message = "Password is mandatory")
    @Size(min = 6, message = "Password must contain at least 6 characters")
    private String password;
    private Roles role;
    private Long profileId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public User toEntity(){
        return new User(this.id, this.name, this.email, this.password, this.role, this.profileId, createdAt, updatedAt);
    }
}
