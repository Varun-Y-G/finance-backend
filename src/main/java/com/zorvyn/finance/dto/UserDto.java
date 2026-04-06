package com.zorvyn.finance.dto;

import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class UserDto {

    public static class CreateRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        @NotNull(message = "Role is required")
        private Role role;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
    }

    public static class UpdateRequest {
        private String email;
        private Role role;
        private Boolean active;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }

        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class Response {
        private Long id;
        private String username;
        private String email;
        private String role;
        private boolean active;
        private LocalDateTime createdAt;

        public static Response from(User user) {
            Response r = new Response();
            r.id = user.getId();
            r.username = user.getUsername();
            r.email = user.getEmail();
            r.role = user.getRole().name();
            r.active = user.isActive();
            r.createdAt = user.getCreatedAt();
            return r;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public boolean isActive() { return active; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
}
