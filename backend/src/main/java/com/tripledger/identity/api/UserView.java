package com.tripledger.identity.api;

import com.tripledger.identity.domain.User;

public record UserView(Long id, String email, String fullName, String department, String role) {
    public static UserView from(User user) {
        return new UserView(user.getId(), user.getEmail(), user.getFullName(), user.getDepartment(), user.getRole());
    }
}
