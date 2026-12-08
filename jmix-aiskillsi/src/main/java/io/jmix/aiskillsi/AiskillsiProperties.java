package io.jmix.aiskillsi;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Settings of the jmix-aiskillsi add-on ({@code jmix.aiskillsi.*}).
 */
@ConfigurationProperties(prefix = "jmix.aiskillsi")
public class AiskillsiProperties {

    /**
     * Where the install commands download the toolkit from.
     */
    public enum Source {
        /**
         * The application serves the toolkit itself under {@link #HOSTING_PATH}: the copy bundled
         * in the add-on, or the one in {@code jmix.aiskillsi.toolkit-dir}. Developers need access
         * to the application only, not to GitHub.
         */
        APP,
        /**
         * The installers and the toolkit come from GitHub.
         */
        GITHUB
    }

    /**
     * Path, relative to the application's context path, under which the toolkit is served in the
     * {@link Source#APP} mode: {@code <path>/<version>/install.sh|install.ps1} and the archives next to them.
     */
    public static final String HOSTING_PATH = "/aiskillsi/toolkit";

    private final Source source;
    private final String publicUrl;
    private final String toolkitDir;
    private final boolean localMcpOnly;
    private final String installersUrl;
    private final String toolkitRawUrl;
    private final String toolkitTreeUrl;
    private final List<String> versions;

    /**
     * @param source         where the commands download the toolkit from; {@code installers-url}, when set,
     *                       takes precedence over both
     * @param publicUrl      the application's address as developers reach it (e.g.
     *                       {@code https://jmix.corp.local}), used in the commands and in the served
     *                       installers. Empty = taken from the browser's request to the application
     * @param toolkitDir     a directory with a newer or customized toolkit, in the add-on's layout
     *                       ({@code <version>/install.sh|install.ps1|jmix-agent-toolkit-<version>.tar.gz|zip},
     *                       written by the add-on's {@code tools/update-toolkit.sh}). Versions found
     *                       there replace the bundled ones. Empty = the bundled copy only
     * @param localMcpOnly   the served installers offer only the MCP servers that run on the developer's
     *                       machine (IntelliJ IDEA, Playwright), not the internet ones (Context7, Jmix docs).
     *                       For networks without internet access
     * @param installersUrl  an external mirror that serves {@code <url>/<version>/install.sh|install.ps1}
     *                       with the toolkit archives next to them. Overrides {@code source}. Empty, or not
     *                       an http(s) address = not used
     * @param toolkitRawUrl  raw-file base of the toolkit repository, ending with {@code /}; the
     *                       installers are {@code <url><version>/install.sh|install.ps1}
     * @param toolkitTreeUrl browsable base of the toolkit repository (documentation link), ending with {@code /}
     * @param versions       toolkit branches offered, newest first; the branch name is also the Jmix
     *                       major version ({@code v3} = Jmix 3)
     */
    public AiskillsiProperties(@DefaultValue("APP") Source source,
                               @DefaultValue("") String publicUrl,
                               @DefaultValue("") String toolkitDir,
                               @DefaultValue("false") boolean localMcpOnly,
                               @DefaultValue("") String installersUrl,
                               @DefaultValue("https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/") String toolkitRawUrl,
                               @DefaultValue("https://github.com/jmix-framework/jmix-agent-toolkit/tree/") String toolkitTreeUrl,
                               @DefaultValue({"v3", "v2"}) List<String> versions) {
        this.source = source;
        this.publicUrl = publicUrl;
        this.toolkitDir = toolkitDir;
        this.localMcpOnly = localMcpOnly;
        this.installersUrl = installersUrl;
        this.toolkitRawUrl = toolkitRawUrl;
        this.toolkitTreeUrl = toolkitTreeUrl;
        this.versions = List.copyOf(versions);
    }

    /**
     * @see #AiskillsiProperties
     */
    public Source getSource() {
        return source;
    }

    /**
     * @see #AiskillsiProperties
     */
    public String getPublicUrl() {
        return publicUrl;
    }

    /**
     * @see #AiskillsiProperties
     */
    public String getToolkitDir() {
        return toolkitDir;
    }

    /**
     * @see #AiskillsiProperties
     */
    public boolean isLocalMcpOnly() {
        return localMcpOnly;
    }

    /**
     * @see #AiskillsiProperties
     */
    public String getInstallersUrl() {
        return installersUrl;
    }

    /**
     * @see #AiskillsiProperties
     */
    public String getToolkitRawUrl() {
        return toolkitRawUrl;
    }

    /**
     * @see #AiskillsiProperties
     */
    public String getToolkitTreeUrl() {
        return toolkitTreeUrl;
    }

    /**
     * @see #AiskillsiProperties
     */
    public List<String> getVersions() {
        return versions;
    }
}
