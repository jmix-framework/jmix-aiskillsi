package io.jmix.aiskillsi.view;

import com.vaadin.flow.router.Route;
import io.jmix.aiskillsi.AgentSkillsInstallers;
import io.jmix.aiskillsi.component.AgentSkillsPanel;
import io.jmix.core.Messages;
import io.jmix.flowui.view.DefaultMainViewParent;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * "Skills for AI agents" as a page of the application (menu item of the add-on).
 */
@Route(value = "aiskillsi/agent-skills", layout = DefaultMainViewParent.class)
@ViewController(id = "aiskillsi_AgentSkillsView")
@ViewDescriptor(path = "agent-skills-view.xml")
public class AgentSkillsView extends StandardView {

    @Autowired
    private AgentSkillsInstallers installers;
    @Autowired
    private Messages messages;

    private AgentSkillsPanel panel;

    @Subscribe
    public void onInit(final InitEvent event) {
        panel = new AgentSkillsPanel(installers, messages);
        panel.setMaxWidth("52rem");
        getContent().add(panel);
    }

    /**
     * @return the panel with the install commands
     */
    public AgentSkillsPanel getPanel() {
        return panel;
    }
}
