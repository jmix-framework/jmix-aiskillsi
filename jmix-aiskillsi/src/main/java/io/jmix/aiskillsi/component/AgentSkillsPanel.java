package io.jmix.aiskillsi.component;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import io.jmix.aiskillsi.AgentSkillsInstallers;
import io.jmix.aiskillsi.toolkit.AgentToolkit;
import io.jmix.core.Messages;

import java.util.List;

/**
 * The content of "Skills for AI agents": what the Jmix agent toolkit is, a Jmix version choice and
 * the bash and PowerShell install one-liners with copy buttons. Used by {@link AgentSkillsDialog}
 * and by the {@code aiskillsi_AgentSkillsView} view; can be embedded in any layout.
 */
@CssImport("./aiskillsi/aiskillsi.css")
public class AgentSkillsPanel extends Composite<VerticalLayout> implements HasSize {

    /*
     * navigator.clipboard exists only in a secure context, and an offline installation is usually served
     * over plain http: fall back to a hidden textarea + execCommand('copy'), placed next to the button so a
     * dialog's focus trap does not take the focus away from it.
     */
    private static final String COPY_JS = """
            const text = $0;
            if (navigator.clipboard && window.isSecureContext) {
                return navigator.clipboard.writeText(text).then(() => true, () => false);
            }
            const area = document.createElement('textarea');
            area.value = text;
            area.setAttribute('readonly', '');
            area.style.position = 'fixed';
            area.style.opacity = '0';
            this.parentNode.appendChild(area);
            area.select();
            let ok = false;
            try { ok = document.execCommand('copy'); } catch (e) { ok = false; }
            area.remove();
            return ok;
            """;

    private final Messages messages;
    private final RadioButtonGroup<String> version;
    private final Pre bash = new Pre();
    private final Pre powerShell = new Pre();
    private final Div served = new Div();

    /**
     * @param installers the install commands
     * @param messages   messages of the add-on
     */
    public AgentSkillsPanel(AgentSkillsInstallers installers, Messages messages) {
        this.messages = messages;
        VerticalLayout content = getContent();
        content.addClassName("aiskillsi-panel");
        content.setPadding(false);
        content.setSpacing(false);

        version = new RadioButtonGroup<>(msg("agentSkills.version"));
        version.setId("aiskillsiVersion");
        version.setItems(installers.getVersions());
        version.setItemLabelGenerator(installers::versionLabel);
        version.addValueChangeListener(e -> {
            bash.setText(installers.bashCommand(e.getValue()));
            powerShell.setText(installers.powerShellCommand(e.getValue()));
        });
        bash.setId("aiskillsiBashCommand");
        powerShell.setId("aiskillsiPowerShellCommand");

        content.add(new Paragraph(msg("agentSkills.intro")),
                version,
                new H4(msg("agentSkills.bash")), command(bash),
                new H4(msg("agentSkills.powerShell")), command(powerShell),
                new Paragraph(msg(switch (installers.getMode()) {
                    case APP -> installers.isLocalMcpOnly() ? "agentSkills.note.app.offline" : "agentSkills.note.app";
                    case MIRROR -> "agentSkills.note.local";
                    case GITHUB -> "agentSkills.note.github";
                })));
        if (installers.getMode() == AgentSkillsInstallers.Mode.APP) {
            served.setId("aiskillsiServedToolkit");
            served.addClassName("aiskillsi-served");
            content.add(served);
            version.addValueChangeListener(e -> showServed(installers, e.getValue()));
        }
        if (installers.getMode() != AgentSkillsInstallers.Mode.MIRROR && !installers.isLocalMcpOnly()) {
            Anchor readme = new Anchor(installers.documentationUrl(installers.getVersions().get(0)),
                    msg("agentSkills.readme"));
            readme.setTarget("_blank");
            version.addValueChangeListener(e -> readme.setHref(installers.documentationUrl(e.getValue())));
            content.add(readme);
        }
        version.setValue(installers.getVersions().get(0));
    }

    /**
     * @return the selected toolkit version
     */
    public String getVersion() {
        return version.getValue();
    }

    /**
     * @param value a toolkit version to select
     */
    public void setVersion(String value) {
        version.setValue(value);
    }

    /**
     * @return the bash one-liner shown
     */
    public String getBashCommand() {
        return bash.getText();
    }

    /**
     * @return the PowerShell one-liner shown
     */
    public String getPowerShellCommand() {
        return powerShell.getText();
    }

    /** The toolkit commit the application serves for the version, and its archives for a manual download. */
    private void showServed(AgentSkillsInstallers installers, String value) {
        served.removeAll();
        installers.servedVersion(value).ifPresent(v -> {
            String text = messages.formatMessage(AgentSkillsPanel.class, "agentSkills.served",
                    AgentToolkit.abbreviate(v.commit()), v.skills());
            served.add(new Span(text));
            for (String extension : List.of("zip", "tar.gz")) {
                installers.archiveUrl(value, extension).ifPresent(url -> {
                    Anchor download = new Anchor(url, v.archive(extension));
                    download.getElement().setAttribute("download", true);
                    download.getElement().setAttribute("router-ignore", true);   // a file, not a view: no client-side navigation
                    download.addClassName("aiskillsi-archive");
                    served.add(download);
                });
            }
        });
    }

    /**
     * @return the text of the served-toolkit line (application mode), empty otherwise
     */
    public String getServedText() {
        return served.getChildren().findFirst().filter(Span.class::isInstance)
                .map(c -> ((Span) c).getText()).orElse("");
    }

    /** A command block with a copy button. */
    private Div command(Pre text) {
        text.addClassName("aiskillsi-command-text");
        Button copy = new Button(msg("agentSkills.copy"), new Icon(VaadinIcon.COPY));
        copy.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
        copy.addClickListener(e -> copy.getElement()
                .executeJs(COPY_JS, text.getText())
                .then(Boolean.class, ok -> copy.setText(msg(Boolean.TRUE.equals(ok)
                        ? "agentSkills.copied" : "agentSkills.copyFailed"))));
        Div block = new Div(text, copy);
        block.addClassName("aiskillsi-command");
        return block;
    }

    private String msg(String key) {
        return messages.getMessage(AgentSkillsPanel.class, key);
    }
}
