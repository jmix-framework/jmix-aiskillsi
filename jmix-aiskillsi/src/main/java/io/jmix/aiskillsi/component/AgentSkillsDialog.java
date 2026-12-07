package io.jmix.aiskillsi.component;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import io.jmix.aiskillsi.AgentSkillsInstallers;
import io.jmix.core.Messages;
import org.springframework.stereotype.Component;

/**
 * Opens "Skills for AI agents" as a dialog — for a link in a user menu, a "Learn more" menu or a
 * toolbar of the host application:
 * <pre>{@code
 * @Autowired
 * private AgentSkillsDialog agentSkillsDialog;
 * ...
 * agentSkillsDialog.open();
 * }</pre>
 */
@Component("aiskillsi_AgentSkillsDialog")
public class AgentSkillsDialog {

    private final AgentSkillsInstallers installers;
    private final Messages messages;

    public AgentSkillsDialog(AgentSkillsInstallers installers, Messages messages) {
        this.installers = installers;
        this.messages = messages;
    }

    /**
     * Opens the dialog in the current UI.
     *
     * @return the opened dialog
     */
    public Dialog open() {
        Dialog dialog = new Dialog();
        dialog.addClassName("aiskillsi-dialog");
        dialog.setHeaderTitle(messages.getMessage(AgentSkillsPanel.class, "agentSkills.header"));
        dialog.setWidth("min(46rem, 96vw)");
        dialog.add(new AgentSkillsPanel(installers, messages));

        Button close = new Button(messages.getMessage(AgentSkillsPanel.class, "agentSkills.close"), e -> dialog.close());
        close.addThemeVariants(ButtonVariant.PRIMARY);
        dialog.getFooter().add(close);
        dialog.open();
        return dialog;
    }
}
