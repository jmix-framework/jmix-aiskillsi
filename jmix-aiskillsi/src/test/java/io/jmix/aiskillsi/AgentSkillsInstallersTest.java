package io.jmix.aiskillsi;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AgentSkillsInstallersTest {

    private static AgentSkillsInstallers installers(String installersUrl) {
        return new AgentSkillsInstallers(new AiskillsiProperties(installersUrl,
                "https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/",
                "https://github.com/jmix-framework/jmix-agent-toolkit/tree/", List.of("v3", "v2")));
    }

    @Test
    void installsFromGitHubByDefault() {
        AgentSkillsInstallers installers = installers("");

        assertThat(installers.isLocal()).isFalse();
        assertThat(installers.bashCommand("v3")).isEqualTo(
                "curl -fsSL https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/v3/install.sh | bash");
        assertThat(installers.powerShellCommand("v2")).isEqualTo(
                "powershell -NoProfile -ExecutionPolicy Bypass -Command \"Invoke-RestMethod "
                        + "'https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/v2/install.ps1' | Invoke-Expression\"");
        assertThat(installers.documentationUrl("v2")).isEqualTo("https://github.com/jmix-framework/jmix-agent-toolkit/tree/v2");
        assertThat(installers.versionLabel("v3")).isEqualTo("Jmix 3");
    }

    @Test
    void installsFromTheMirrorWhenConfigured() {
        AgentSkillsInstallers installers = installers(" http://docs.corp.local:8110/skills/ ");

        assertThat(installers.isLocal()).isTrue();
        assertThat(installers.bashCommand("v3")).isEqualTo("curl -fsSL http://docs.corp.local:8110/skills/v3/install.sh | bash");
        assertThat(installers.installerUrl("v2", "install.ps1")).isEqualTo("http://docs.corp.local:8110/skills/v2/install.ps1");
    }

    @Test
    void ignoresAnAddressWithoutScheme() {
        // a deployment template renders "${DOCS_URL}/skills" as "/skills" when the variable is empty
        assertThat(installers("/skills").isLocal()).isFalse();
    }
}
