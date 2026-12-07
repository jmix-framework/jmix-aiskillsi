package io.jmix.aiskillsi;

import com.vaadin.flow.component.dialog.Dialog;
import io.jmix.aiskillsi.component.AgentSkillsDialog;
import io.jmix.aiskillsi.component.AgentSkillsPanel;
import io.jmix.aiskillsi.view.AgentSkillsView;
import io.jmix.flowui.ViewNavigators;
import io.jmix.flowui.testassist.FlowuiTestAssistConfiguration;
import io.jmix.flowui.testassist.UiTest;
import io.jmix.flowui.testassist.UiTestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The page and the dialog show the install one-liners of the selected Jmix version, from the
 * mirror configured here.
 */
@UiTest(viewBasePackages = {"io.jmix.aiskillsi.view", "io.jmix.aiskillsi.test_support.view"})
@SpringBootTest(classes = {AiskillsiTestConfiguration.class, FlowuiTestAssistConfiguration.class},
        properties = "jmix.aiskillsi.installers-url=http://docs.corp.local:8110/skills")
class AgentSkillsUiTest {

    @Autowired
    ViewNavigators viewNavigators;
    @Autowired
    AgentSkillsDialog agentSkillsDialog;

    @Test
    void pageShowsTheCommandsOfTheSelectedVersion() {
        viewNavigators.view(UiTestUtils.getCurrentView(), AgentSkillsView.class).navigate();
        AgentSkillsView view = UiTestUtils.getCurrentView();
        AgentSkillsPanel panel = view.getPanel();

        assertThat(panel.getVersion()).isEqualTo("v3");
        assertThat(panel.getBashCommand()).isEqualTo("curl -fsSL http://docs.corp.local:8110/skills/v3/install.sh | bash");

        panel.setVersion("v2");
        assertThat(panel.getPowerShellCommand()).contains("http://docs.corp.local:8110/skills/v2/install.ps1");
    }

    @Test
    void dialogOpensWithThePanel() {
        Dialog dialog = agentSkillsDialog.open();

        assertThat(dialog.isOpened()).isTrue();
        assertThat(dialog.getChildren().anyMatch(AgentSkillsPanel.class::isInstance)).isTrue();
        dialog.close();
    }
}
