package io.jmix.aiskillsi.toolkit;

import io.jmix.aiskillsi.AiskillsiProperties;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Serves the agent toolkit at {@code <application>/aiskillsi/toolkit/<version>/<file>} without a login (the
 * developer runs {@code curl ... | bash} in a terminal): {@code install.sh}, {@code install.ps1} and
 * {@code jmix-agent-toolkit-<version>.tar.gz|zip}. Everything else is 404.
 */
public class AgentToolkitServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(AgentToolkitServlet.class);

    private final transient AgentToolkit toolkit;
    private final transient AiskillsiProperties properties;

    public AgentToolkitServlet(AgentToolkit toolkit, AiskillsiProperties properties) {
        this.toolkit = toolkit;
        this.properties = properties;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String info = request.getPathInfo() == null ? "" : request.getPathInfo();
        String[] parts = info.startsWith("/") ? info.substring(1).split("/", -1) : new String[0];
        if (parts.length == 1 && parts[0].isEmpty() || parts.length == 0) {
            listing(response);
            return;
        }
        if (parts.length != 2 || toolkit.getVersion(parts[0]).isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String version = parts[0];
        String file = parts[1];
        if ("install.sh".equals(file) || "install.ps1".equals(file)) {
            String toolkitUrl = ToolkitUrls.toolkitUrl(properties, request);
            if (!AgentToolkit.isSafeUrl(toolkitUrl)) {
                log.warn("Not serving {}: the application address {} cannot be written into an installer; "
                        + "set jmix.aiskillsi.public-url", file, toolkitUrl);
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            Optional<String> text = toolkit.installer(version, file, toolkitUrl);
            if (text.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] body = text.get().getBytes(StandardCharsets.UTF_8);
            // text/plain, as raw.githubusercontent.com serves them: Invoke-RestMethod then returns the script as a string
            response.setContentType("text/plain;charset=UTF-8");
            write(response, body, file);
            return;
        }
        Optional<byte[]> archive = toolkit.archive(version, file);
        if (archive.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(file.endsWith(".zip") ? "application/zip" : "application/gzip");
        write(response, archive.get(), file);
    }

    private void listing(HttpServletResponse response) throws IOException {
        StringBuilder text = new StringBuilder("Jmix agent toolkit\n");
        for (AgentToolkit.Version v : toolkit.getVersions()) {
            text.append(v.name()).append(' ').append(AgentToolkit.abbreviate(v.commit()))
                    .append(": install.sh install.ps1 ").append(String.join(" ", v.archives())).append('\n');
        }
        response.setContentType("text/plain;charset=UTF-8");
        write(response, text.toString().getBytes(StandardCharsets.UTF_8), null);
    }

    private static void write(HttpServletResponse response, byte[] body, String fileName) throws IOException {
        response.setHeader("Cache-Control", "no-cache");
        if (fileName != null && !fileName.startsWith("install.")) {
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        }
        response.setContentLength(body.length);
        response.getOutputStream().write(body);
    }
}
