package io.jmix.aiskillsi;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Settings of the jmix-aiskillsi add-on ({@code jmix.aiskillsi.*}).
 */
@ConfigurationProperties(prefix = "jmix.aiskillsi")
public class AiskillsiProperties {

    private final String installersUrl;
    private final String toolkitRawUrl;
    private final String toolkitTreeUrl;
    private final List<String> versions;

    /**
     * @param installersUrl  where this installation serves the toolkit installers itself:
     *                       {@code <url>/<version>/install.sh|install.ps1} with the toolkit archives
     *                       next to them (an offline mirror). Empty, or not an http(s) address = GitHub
     * @param toolkitRawUrl  raw-file base of the toolkit repository, ending with {@code /}; the
     *                       installers are {@code <url><version>/install.sh|install.ps1}
     * @param toolkitTreeUrl browsable base of the toolkit repository (documentation link), ending with {@code /}
     * @param versions       toolkit branches offered, newest first; the branch name is also the Jmix
     *                       major version ({@code v3} = Jmix 3)
     */
    public AiskillsiProperties(@DefaultValue("") String installersUrl,
                               @DefaultValue("https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/") String toolkitRawUrl,
                               @DefaultValue("https://github.com/jmix-framework/jmix-agent-toolkit/tree/") String toolkitTreeUrl,
                               @DefaultValue({"v3", "v2"}) List<String> versions) {
        this.installersUrl = installersUrl;
        this.toolkitRawUrl = toolkitRawUrl;
        this.toolkitTreeUrl = toolkitTreeUrl;
        this.versions = List.copyOf(versions);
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
