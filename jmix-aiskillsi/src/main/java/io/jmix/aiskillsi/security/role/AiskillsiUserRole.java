package io.jmix.aiskillsi.security.role;

import io.jmix.security.role.annotation.ResourceRole;
import io.jmix.securityflowui.role.annotation.MenuPolicy;
import io.jmix.securityflowui.role.annotation.ViewPolicy;

/**
 * Opens the "Skills for AI agents" page and its menu item. The dialog
 * ({@code AgentSkillsDialog}) needs no role: it is not a view.
 */
@ResourceRole(name = "AI skills: agent toolkit page", code = AiskillsiUserRole.CODE)
public interface AiskillsiUserRole {

    String CODE = "aiskillsi-user";

    @ViewPolicy(viewIds = "aiskillsi_AgentSkillsView")
    @MenuPolicy(menuIds = "aiskillsi_AgentSkillsView")
    void agentSkillsPage();
}
