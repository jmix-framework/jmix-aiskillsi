package io.jmix.aiskillsi;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The install commands of the Jmix agent toolkit (github.com/jmix-framework/jmix-agent-toolkit —
 * skills, project guidelines and MCP registration for Claude Code, Codex, OpenCode, Junie and
 * Cline): a bash and a PowerShell one-liner per toolkit version. The installers come from GitHub,
 * or — when {@code jmix.aiskillsi.installers-url} is set — from the installation's own mirror, so
 * that the installer needs no internet.
 */
@Component("aiskillsi_AgentSkillsInstallers")
public class AgentSkillsInstallers {

    private final String installersUrl;
    private final String rawUrl;
    private final String treeUrl;
    private final List<String> versions;

    public AgentSkillsInstallers(AiskillsiProperties properties) {
        String url = properties.getInstallersUrl() == null ? "" : properties.getInstallersUrl().trim();
        url = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        // a deployment template may render "${DOCS_URL}/skills" as "/skills" when the variable is empty
        this.installersUrl = url.matches("(?i)https?://.+") ? url : "";
        this.rawUrl = withSlash(properties.getToolkitRawUrl());
        this.treeUrl = withSlash(properties.getToolkitTreeUrl());
        this.versions = properties.getVersions().isEmpty() ? List.of("v3") : properties.getVersions();
    }

    /**
     * @return whether the installers come from the installation's own mirror rather than GitHub
     */
    public boolean isLocal() {
        return !installersUrl.isEmpty();
    }

    /**
     * @return toolkit versions (branches), newest first
     */
    public List<String> getVersions() {
        return versions;
    }

    /**
     * @param version a toolkit version, e.g. {@code v3}
     * @return the label shown for it, e.g. "Jmix 3"
     */
    public String versionLabel(String version) {
        return "Jmix " + (version.startsWith("v") ? version.substring(1) : version);
    }

    /**
     * @param version a toolkit version
     * @param file    {@code install.sh} or {@code install.ps1}
     * @return where the installer is downloaded from
     */
    public String installerUrl(String version, String file) {
        return (isLocal() ? installersUrl + "/" : rawUrl) + version + "/" + file;
    }

    /**
     * @param version a toolkit version
     * @return the Linux/macOS one-liner
     */
    public String bashCommand(String version) {
        return "curl -fsSL " + installerUrl(version, "install.sh") + " | bash";
    }

    /**
     * Works from PowerShell and cmd alike, whatever the execution policy is.
     *
     * @param version a toolkit version
     * @return the Windows one-liner
     */
    public String powerShellCommand(String version) {
        return "powershell -NoProfile -ExecutionPolicy Bypass -Command \"Invoke-RestMethod '"
                + installerUrl(version, "install.ps1") + "' | Invoke-Expression\"";
    }

    /**
     * @param version a toolkit version
     * @return the toolkit's documentation for it on GitHub
     */
    public String documentationUrl(String version) {
        return treeUrl + version;
    }

    private static String withSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }
}
