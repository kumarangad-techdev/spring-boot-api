package com.tripledger.identity.application;

import com.tripledger.identity.domain.User;
import com.tripledger.shared.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AccessPolicy {
    public boolean isManager(User user) {
        return "ADMIN".equals(user.getRole()) || "MANAGER".equals(user.getRole());
    }
    public void requireManager(User user) {
        if (!isManager(user)) throw new ApiException(HttpStatus.FORBIDDEN, "This action requires a manager or admin account.");
    }
    public void requireOwnerOrManager(User actor, User owner) {
        if (!actor.getId().equals(owner.getId()) && !isManager(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only access your own travel requests.");
        }
    }
}
