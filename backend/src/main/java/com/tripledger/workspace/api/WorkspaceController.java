package com.tripledger.workspace.api;

import com.tripledger.audit.api.AuditView;
import com.tripledger.audit.application.AuditLogService;
import com.tripledger.expense.application.ExpensePolicyService;
import com.tripledger.identity.application.CurrentUserService;
import com.tripledger.workspace.application.WorkspaceQueryService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WorkspaceController {
    private final WorkspaceQueryService workspace;
    private final CurrentUserService currentUser;
    private final ExpensePolicyService policies;
    private final AuditLogService audit;

    public WorkspaceController(WorkspaceQueryService workspace, CurrentUserService currentUser,
                               ExpensePolicyService policies, AuditLogService audit) {
        this.workspace = workspace;
        this.currentUser = currentUser;
        this.policies = policies;
        this.audit = audit;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Authentication authentication) {
        return workspace.dashboard(currentUser.requireUser(authentication));
    }

    @GetMapping("/reports")
    public Map<String, Object> reports(Authentication authentication) {
        return workspace.reports(currentUser.requireUser(authentication));
    }

    @GetMapping("/policies")
    public List<Map<String, Object>> policies() {
        return policies.policies();
    }

    @GetMapping("/activity")
    public List<AuditView> activity(Authentication authentication) {
        return audit.recentFor(currentUser.requireUser(authentication));
    }
}
