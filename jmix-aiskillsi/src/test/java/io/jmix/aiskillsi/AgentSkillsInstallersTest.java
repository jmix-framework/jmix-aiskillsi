package io.jmix.aiskillsi;

import io.jmix.aiskillsi.toolkit.AgentToolkit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AgentSkillsInstallersTest {

    static AiskillsiProperties properties(AiskillsiProperties.Source source, String publicUrl, String installersUrl) {
        return new AiskillsiProperties(source, publicUrl, "", false, installersUrl,
                "https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/",
                "https://github.com/jmix-framework/jmix-agent-toolkit/tree/", List.of("v3", "v2"));
    }

    private static AgentSkillsInstallers installers(AiskillsiProperties properties) {
        return new AgentSkillsInstallers(properties, new AgentToolkit(properties));
    }

    @Test
    void installsFromGitHubWhenAsked() {
        AgentSkillsInstallers installers = installers(properties(AiskillsiProperties.Source.GITHUB, "", ""));

        assertThat(installers.getMode()).isEqualTo(AgentSkillsInstallers.Mode.GITHUB);
        assertThat(installers.isLocal()).isFalse();
        assertThat(installers.bashCommand("v3")).isEqualTo(
                "curl -fsSL https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/v3/install.sh | bash");
        assertThat(installers.powerShellCommand("v2")).isEqualTo(
                "powershell -NoProfile -ExecutionPolicy Bypass -Command \"Invoke-RestMethod "
                        + "'https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/v2/install.ps1' | Invoke-Expression\"");
        assertThat(installers.documentationUrl("v2")).isEqualTo("https://github.com/jmix-framework/jmix-agent-toolkit/tree/v2");
        assertThat(installers.versionLabel("v3")).isEqualTo("Jmix 3");
        assertThat(installers.archiveUrl("v3", "zip")).isEmpty();
    }

    @Test
    void installsFromTheApplicationByDefault() {
        AgentSkillsInstallers installers = installers(properties(AiskillsiProperties.Source.APP, "https://jmix.corp.local/app/", ""));

        assertThat(installers.getMode()).isEqualTo(AgentSkillsInstallers.Mode.APP);
        assertThat(installers.isLocal()).isTrue();
        assertThat(installers.getVersions()).containsExactly("v3", "v2");
        assertThat(installers.bashCommand("v3"))
                .isEqualTo("curl -fsSL https://jmix.corp.local/app/aiskillsi/toolkit/v3/install.sh | bash");
        assertThat(installers.installerUrl("v2", "install.ps1"))
                .isEqualTo("https://jmix.corp.local/app/aiskillsi/toolkit/v2/install.ps1");
        assertThat(installers.archiveUrl("v3", "zip"))
                .contains("https://jmix.corp.local/app/aiskillsi/toolkit/v3/jmix-agent-toolkit-v3.zip");
        assertThat(installers.servedVersion("v3")).hasValueSatisfying(v -> {
            assertThat(v.commit()).hasSize(40);
            assertThat(v.skills()).isPositive();
            assertThat(v.origin()).isEqualTo("bundled");
        });
    }

    @Test
    void fallsBackToGitHubAddressesWithoutARequestOrPublicUrl() {
        // outside a UI request the application's address is unknown; GitHub serves the same toolkit
        AgentSkillsInstallers installers = installers(properties(AiskillsiProperties.Source.APP, "", ""));

        assertThat(installers.getMode()).isEqualTo(AgentSkillsInstallers.Mode.APP);
        assertThat(installers.bashCommand("v3")).isEqualTo(
                "curl -fsSL https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/v3/install.sh | bash");
    }

    @Test
    void offersOnlyTheVersionsTheApplicationServes() {
        AiskillsiProperties p = new AiskillsiProperties(AiskillsiProperties.Source.APP, "https://a.example", "", false, "",
                "https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/",
                "https://github.com/jmix-framework/jmix-agent-toolkit/tree/", List.of("v4", "v3"));

        assertThat(installers(p).getVersions()).containsExactly("v3");
    }

    @Test
    void installsFromTheMirrorWhenConfigured() {
        AgentSkillsInstallers installers = installers(properties(AiskillsiProperties.Source.APP, "",
                " http://docs.corp.local:8110/skills/ "));

        assertThat(installers.getMode()).isEqualTo(AgentSkillsInstallers.Mode.MIRROR);
        assertThat(installers.bashCommand("v3")).isEqualTo("curl -fsSL http://docs.corp.local:8110/skills/v3/install.sh | bash");
        assertThat(installers.installerUrl("v2", "install.ps1")).isEqualTo("http://docs.corp.local:8110/skills/v2/install.ps1");
    }

    @Test
    void ignoresAMirrorAddressWithoutScheme() {
        // a deployment template renders "${DOCS_URL}/skills" as "/skills" when the variable is empty
        assertThat(installers(properties(AiskillsiProperties.Source.GITHUB, "", "/skills")).isLocal()).isFalse();
    }
}
