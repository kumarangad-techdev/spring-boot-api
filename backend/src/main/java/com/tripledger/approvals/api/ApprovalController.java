package com.tripledger.approvals.api;

import com.tripledger.approvals.application.ApprovalQueueService;
import com.tripledger.identity.application.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {
    private final ApprovalQueueService approvals;
    private final CurrentUserService currentUser;

    public ApprovalController(ApprovalQueueService approvals, CurrentUserService currentUser) {
        this.approvals = approvals;
        this.currentUser = currentUser;
    }

    @GetMapping
    public Map<String, Object> pending(Authentication authentication) {
        return approvals.pendingFor(currentUser.requireUser(authentication));
    }
}
