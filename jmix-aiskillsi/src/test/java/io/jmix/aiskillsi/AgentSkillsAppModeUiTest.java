package io.jmix.aiskillsi;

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
 * By default the page shows commands that download from the application itself, with the served toolkit commit.
 */
@UiTest(viewBasePackages = {"io.jmix.aiskillsi.view", "io.jmix.aiskillsi.test_support.view"})
@SpringBootTest(classes = {AiskillsiTestConfiguration.class, FlowuiTestAssistConfiguration.class},
        properties = "jmix.aiskillsi.public-url=https://jmix.corp.local")
class AgentSkillsAppModeUiTest {

    @Autowired
    ViewNavigators viewNavigators;

    @Test
    void pageShowsCommandsThatDownloadFromTheApplication() {
        viewNavigators.view(UiTestUtils.getCurrentView(), AgentSkillsView.class).navigate();
        AgentSkillsView view = UiTestUtils.getCurrentView();
        AgentSkillsPanel panel = view.getPanel();

        assertThat(panel.getBashCommand())
                .isEqualTo("curl -fsSL https://jmix.corp.local/aiskillsi/toolkit/v3/install.sh | bash");
        assertThat(panel.getServedText()).startsWith("Served toolkit: commit ").contains(" skills");

        panel.setVersion("v2");
        assertThat(panel.getPowerShellCommand()).contains("'https://jmix.corp.local/aiskillsi/toolkit/v2/install.ps1'");
        assertThat(panel.getServedText()).startsWith("Served toolkit: commit ");
    }
}
