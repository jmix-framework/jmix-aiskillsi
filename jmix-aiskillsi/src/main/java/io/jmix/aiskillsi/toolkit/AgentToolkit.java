package io.jmix.aiskillsi.toolkit;

import io.jmix.aiskillsi.AiskillsiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The copy of the Jmix agent toolkit this application serves ({@code jmix.aiskillsi.source=APP}): per version
 * (toolkit branch) the archives as GitHub serves them and the two installers, rewritten so that they download
 * the archive from the application instead of {@code codeload.github.com}.
 * <p>
 * The add-on bundles the branches written by its {@code tools/update-toolkit.sh}; {@code jmix.aiskillsi.toolkit-dir}
 * may hold newer or customized ones in the same layout, which then replace the bundled versions. A version
 * whose installer no longer has the line the add-on rewrites is left out (and logged): serving it would send
 * the developer to GitHub after all.
 */
@Component("aiskillsi_AgentToolkit")
public class AgentToolkit {

    private static final Logger log = LoggerFactory.getLogger(AgentToolkit.class);

    static final String BUNDLE = "io/jmix/aiskillsi/toolkit/";

    /** The archive download of install.sh, as the toolkit writes it. */
    static final String SH_ARCHIVE =
            "\"https://codeload.github.com/${REPO_OWNER}/${REPO_NAME}/tar.gz/${CONTENT_REF}\"";
    /** The archive download of install.ps1, as the toolkit writes it. */
    static final String PS_ARCHIVE =
            "\"https://codeload.github.com/$($script:RepoOwner)/$($script:RepoName)/zip/$ContentRef\"";
    private static final Pattern SH_MCP = Pattern.compile("(?m)^MCP_SERVERS_ALL=\"([^\"]*)\"");
    private static final Pattern PS_MCP = Pattern.compile("(?m)^\\$script:AllMcpServers = @\\(([^)]*)\\)");
    /** The MCP servers that run on the developer's machine; the others are internet services. */
    static final List<String> LOCAL_MCP_SERVERS = List.of("jetbrains", "playwright");
    /**
     * What may stand in a URL written into the installers' double-quoted strings and into the unquoted
     * one-liners: no shell or PowerShell metacharacters ({@code $ ` " ' & ; ( ) |} and the like).
     */
    private static final Pattern SAFE_URL = Pattern.compile("https?://[A-Za-z0-9.\\-_~:/%\\[\\]@]+");

    /**
     * One toolkit version the application serves.
     *
     * @param name    the branch, e.g. {@code v3}
     * @param commit  the toolkit commit, when known
     * @param skills  how many skills it has, when known (0 otherwise)
     * @param origin  {@code bundled} or the directory it was read from
     */
    public record Version(String name, String commit, int skills, String origin) {
        /**
         * @return the archive file names, {@code jmix-agent-toolkit-<name>.tar.gz} and {@code .zip}
         */
        public List<String> archives() {
            return List.of(archive("tar.gz"), archive("zip"));
        }

        /**
         * @param extension {@code tar.gz} or {@code zip}
         * @return {@code jmix-agent-toolkit-<name>.<extension>}
         */
        public String archive(String extension) {
            return "jmix-agent-toolkit-" + name + "." + extension;
        }
    }

    private record Served(Version version, byte[] tarGz, byte[] zip, String installSh, String installPs1) {
    }

    private final boolean localMcpOnly;
    private final Map<String, Served> versions = new LinkedHashMap<>();

    public AgentToolkit(AiskillsiProperties properties) {
        this.localMcpOnly = properties.isLocalMcpOnly();
        if (properties.getSource() != AiskillsiProperties.Source.APP) {
            return;
        }
        Map<String, Served> found = new LinkedHashMap<>(bundled());
        String dir = properties.getToolkitDir() == null ? "" : properties.getToolkitDir().trim();
        if (!dir.isEmpty()) {
            found.putAll(fromDirectory(Path.of(dir)));
        }
        found.forEach((name, files) -> {
            String problem = problem(files);
            if (problem == null) {
                versions.put(name, files);
            } else {
                log.error("Agent toolkit {} ({}) is not served: {}", name, files.version().origin(), problem);
            }
        });
        log.info("Agent toolkit served by the application: {}", versions.values().stream()
                .map(f -> f.version().name() + "@" + abbreviate(f.version().commit()) + " (" + f.version().origin() + ")")
                .collect(Collectors.joining(", ")));
    }

    /**
     * @return the versions served, in the order of the bundle / directory
     */
    public List<Version> getVersions() {
        return versions.values().stream().map(Served::version).toList();
    }

    /**
     * @param name a version (toolkit branch)
     * @return it, when served
     */
    public Optional<Version> getVersion(String name) {
        return Optional.ofNullable(versions.get(name)).map(Served::version);
    }

    /**
     * @param name     a version
     * @param fileName {@code jmix-agent-toolkit-<version>.tar.gz} or {@code .zip}
     * @return the archive bytes, when served
     */
    public Optional<byte[]> archive(String name, String fileName) {
        Served files = versions.get(name);
        if (files == null) {
            return Optional.empty();
        }
        if (fileName.equals(files.version().archive("tar.gz"))) {
            return Optional.of(files.tarGz());
        }
        if (fileName.equals(files.version().archive("zip"))) {
            return Optional.of(files.zip());
        }
        return Optional.empty();
    }

    /**
     * The installer, with its archive download pointed at {@code <toolkitUrl>/<ref>/jmix-agent-toolkit-<ref>.<ext>}
     * and — with {@code jmix.aiskillsi.local-mcp-only} — only the MCP servers that need no internet.
     *
     * @param name       a version
     * @param fileName   {@code install.sh} or {@code install.ps1}
     * @param toolkitUrl absolute URL of the toolkit root ({@code <application>/aiskillsi/toolkit}), no trailing slash
     * @return the installer text, when served
     * @throws IllegalArgumentException if {@code toolkitUrl} is not a plain http(s) URL
     */
    public Optional<String> installer(String name, String fileName, String toolkitUrl) {
        Served files = versions.get(name);
        if (files == null || !("install.sh".equals(fileName) || "install.ps1".equals(fileName))) {
            return Optional.empty();
        }
        if (!isSafeUrl(toolkitUrl)) {
            throw new IllegalArgumentException("Not a plain http(s) URL: " + toolkitUrl);
        }
        if ("install.sh".equals(fileName)) {
            String text = files.installSh().replace(SH_ARCHIVE,
                    "\"" + toolkitUrl + "/${CONTENT_REF}/${REPO_NAME}-${CONTENT_REF}.tar.gz\"");
            return Optional.of(localMcpOnly ? onlyLocalMcp(text, SH_MCP, " ", "") : text);
        }
        String text = files.installPs1().replace(PS_ARCHIVE,
                "\"" + toolkitUrl + "/$ContentRef/$($script:RepoName)-$ContentRef.zip\"");
        return Optional.of(localMcpOnly ? onlyLocalMcp(text, PS_MCP, ", ", "'") : text);
    }

    /**
     * @param url a URL
     * @return whether it may be written into the installers' quoted strings as is
     */
    public static boolean isSafeUrl(String url) {
        return url != null && SAFE_URL.matcher(url).matches();
    }

    /**
     * @param commit a commit id, or null
     * @return its first 10 characters, or "unknown"
     */
    public static String abbreviate(String commit) {
        return commit == null || commit.isBlank() ? "unknown" : commit.substring(0, Math.min(10, commit.length()));
    }

    private static String onlyLocalMcp(String text, Pattern line, String separator, String quote) {
        Matcher m = line.matcher(text);
        if (!m.find()) {
            return text;
        }
        String servers = Arrays.stream(m.group(1).split("[,\\s]+"))
                .map(s -> s.replace("'", "").replace("\"", "").trim())
                .filter(LOCAL_MCP_SERVERS::contains)
                .map(s -> quote + s + quote)
                .collect(Collectors.joining(separator));
        String start = m.group().substring(0, m.start(1) - m.start());
        String end = m.group().substring(m.end(1) - m.start());
        return text.substring(0, m.start()) + start + servers + end
                + "  # jmix.aiskillsi.local-mcp-only: no internet MCP servers" + text.substring(m.end());
    }

    private String problem(Served files) {
        if (!files.installSh().contains(SH_ARCHIVE)) {
            return "install.sh no longer downloads " + SH_ARCHIVE;
        }
        if (!files.installPs1().contains(PS_ARCHIVE)) {
            return "install.ps1 no longer downloads " + PS_ARCHIVE;
        }
        if (localMcpOnly && !(SH_MCP.matcher(files.installSh()).find() && PS_MCP.matcher(files.installPs1()).find())) {
            return "the installers no longer list their MCP servers where local-mcp-only expects them";
        }
        return null;
    }

    private static Map<String, Served> bundled() {
        Map<String, Served> result = new LinkedHashMap<>();
        Properties info = properties(new ClassPathResource(BUNDLE + "toolkit.properties"));
        for (String name : info.getProperty("branches", "").split(",")) {
            name = name.trim();
            if (name.isEmpty()) {
                continue;
            }
            Version version = version(name, info, "bundled");
            String base = BUNDLE + name + "/";
            result.put(name, new Served(version,
                    bytes(new ClassPathResource(base + version.archive("tar.gz"))),
                    bytes(new ClassPathResource(base + version.archive("zip"))),
                    text(new ClassPathResource(base + "install.sh")),
                    text(new ClassPathResource(base + "install.ps1"))));
        }
        return result;
    }

    private static Map<String, Served> fromDirectory(Path dir) {
        Map<String, Served> result = new LinkedHashMap<>();
        if (!Files.isDirectory(dir)) {
            log.error("jmix.aiskillsi.toolkit-dir {} is not a directory; serving the bundled toolkit only", dir);
            return result;
        }
        Path infoFile = dir.resolve("toolkit.properties");
        Properties info = new Properties();
        if (Files.isRegularFile(infoFile)) {
            try (InputStream in = Files.newInputStream(infoFile)) {
                info.load(in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        List<Path> subdirs = new ArrayList<>();
        try (var list = Files.list(dir)) {
            list.filter(Files::isDirectory).sorted().forEach(subdirs::add);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        for (Path sub : subdirs) {
            String name = sub.getFileName().toString();
            Version version = version(name, info, dir.toString());
            Path tarGz = sub.resolve(version.archive("tar.gz"));
            Path zip = sub.resolve(version.archive("zip"));
            Path sh = sub.resolve("install.sh");
            Path ps1 = sub.resolve("install.ps1");
            if (!(Files.isRegularFile(tarGz) && Files.isRegularFile(zip) && Files.isRegularFile(sh) && Files.isRegularFile(ps1))) {
                log.warn("{} has no complete toolkit ({}, {}, install.sh, install.ps1); skipped",
                        sub, version.archive("tar.gz"), version.archive("zip"));
                continue;
            }
            try {
                result.put(name, new Served(version, Files.readAllBytes(tarGz), Files.readAllBytes(zip),
                        Files.readString(sh, StandardCharsets.UTF_8), Files.readString(ps1, StandardCharsets.UTF_8)));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return result;
    }

    private static Version version(String name, Properties info, String origin) {
        int skills;
        try {
            skills = Integer.parseInt(info.getProperty(name + ".skills", "0").trim());
        } catch (NumberFormatException e) {
            skills = 0;
        }
        return new Version(name, info.getProperty(name + ".commit", ""), skills, origin);
    }

    private static Properties properties(ClassPathResource resource) {
        Properties info = new Properties();
        if (resource.exists()) {
            try (InputStream in = resource.getInputStream()) {
                info.load(in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return info;
    }

    private static byte[] bytes(ClassPathResource resource) {
        try (InputStream in = resource.getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Bundled toolkit file missing: " + resource.getPath(), e);
        }
    }

    private static String text(ClassPathResource resource) {
        return new String(bytes(resource), StandardCharsets.UTF_8);
    }
}
