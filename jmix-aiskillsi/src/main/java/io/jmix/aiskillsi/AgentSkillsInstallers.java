package io.jmix.aiskillsi;

import com.vaadin.flow.server.VaadinServletRequest;
import io.jmix.aiskillsi.toolkit.AgentToolkit;
import io.jmix.aiskillsi.toolkit.ToolkitUrls;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * The install commands of the Jmix agent toolkit (github.com/jmix-framework/jmix-agent-toolkit —
 * skills, project guidelines and MCP registration for Claude Code, Codex, OpenCode, Junie and
 * Cline): a bash and a PowerShell one-liner per toolkit version. The installers and the toolkit come from
 * <ul>
 *     <li>an external mirror, when {@code jmix.aiskillsi.installers-url} is set ({@link Mode#MIRROR});</li>
 *     <li>the application itself, by default ({@code jmix.aiskillsi.source=APP}, {@link Mode#APP}) — see
 *     {@link AgentToolkit};</li>
 *     <li>GitHub ({@code jmix.aiskillsi.source=GITHUB}, {@link Mode#GITHUB}).</li>
 * </ul>
 */
@Component("aiskillsi_AgentSkillsInstallers")
public class AgentSkillsInstallers {

    /**
     * Where the commands download from.
     */
    public enum Mode {
        /** An external mirror ({@code jmix.aiskillsi.installers-url}). */
        MIRROR,
        /** This application. */
        APP,
        /** GitHub. */
        GITHUB
    }

    private final AiskillsiProperties properties;
    private final AgentToolkit toolkit;
    private final Mode mode;
    private final String installersUrl;
    private final String rawUrl;
    private final String treeUrl;
    private final List<String> versions;

    public AgentSkillsInstallers(AiskillsiProperties properties, AgentToolkit toolkit) {
        this.properties = properties;
        this.toolkit = toolkit;
        String url = properties.getInstallersUrl() == null ? "" : properties.getInstallersUrl().trim();
        url = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        // a deployment template may render "${DOCS_URL}/skills" as "/skills" when the variable is empty
        this.installersUrl = url.matches("(?i)https?://.+") ? url : "";
        this.rawUrl = withSlash(properties.getToolkitRawUrl());
        this.treeUrl = withSlash(properties.getToolkitTreeUrl());
        List<String> wanted = properties.getVersions().isEmpty() ? List.of("v3") : properties.getVersions();
        if (!installersUrl.isEmpty()) {
            mode = Mode.MIRROR;
            versions = wanted;
        } else if (properties.getSource() == AiskillsiProperties.Source.APP
                && wanted.stream().anyMatch(v -> toolkit.getVersion(v).isPresent())) {
            mode = Mode.APP;
            versions = wanted.stream().filter(v -> toolkit.getVersion(v).isPresent()).toList();
        } else {
            mode = Mode.GITHUB;
            versions = wanted;
        }
    }

    /**
     * @return where the commands download from
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * @return whether the installers come from this installation (the application or a mirror) rather than GitHub
     */
    public boolean isLocal() {
        return mode != Mode.GITHUB;
    }

    /**
     * @return whether the served installers offer only the MCP servers that need no internet
     */
    public boolean isLocalMcpOnly() {
        return mode == Mode.APP && properties.isLocalMcpOnly();
    }

    /**
     * @return toolkit versions (branches), newest first
     */
    public List<String> getVersions() {
        return versions;
    }

    /**
     * @param version a toolkit version
     * @return the toolkit served for it by the application ({@link Mode#APP} only)
     */
    public Optional<AgentToolkit.Version> servedVersion(String version) {
        return mode == Mode.APP ? toolkit.getVersion(version) : Optional.empty();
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
        return base() + version + "/" + file;
    }

    /**
     * @param version   a toolkit version
     * @param extension {@code tar.gz} or {@code zip}
     * @return where the application serves the toolkit archive ({@link Mode#APP}), if it does
     */
    public Optional<String> archiveUrl(String version, String extension) {
        String toolkitUrl = mode == Mode.APP ? appToolkitUrl() : null;
        return toolkitUrl == null ? Optional.empty()
                : servedVersion(version).map(v -> toolkitUrl + "/" + version + "/" + v.archive(extension));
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

    private String base() {
        return switch (mode) {
            case MIRROR -> installersUrl + "/";
            case APP -> {
                String toolkitUrl = appToolkitUrl();
                // no request to take the address from (and no public-url): GitHub serves the same toolkit
                yield toolkitUrl == null ? rawUrl : toolkitUrl + "/";
            }
            case GITHUB -> rawUrl;
        };
    }

    private String appToolkitUrl() {
        HttpServletRequest request = VaadinServletRequest.getCurrent() == null ? null
                : VaadinServletRequest.getCurrent().getHttpServletRequest();
        String url = ToolkitUrls.toolkitUrl(properties, request);
        return AgentToolkit.isSafeUrl(url) ? url : null;
    }

    private static String withSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }
}
