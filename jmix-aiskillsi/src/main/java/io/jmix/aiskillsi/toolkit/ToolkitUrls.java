package io.jmix.aiskillsi.toolkit;

import io.jmix.aiskillsi.AiskillsiProperties;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The address of the toolkit served by the application: {@code <application>/aiskillsi/toolkit}. The
 * application part is {@code jmix.aiskillsi.public-url} when set, otherwise it comes from the request being
 * served (scheme, host, port and context path, as the servlet container sees them — behind a reverse proxy set
 * {@code server.forward-headers-strategy} or {@code jmix.aiskillsi.public-url}).
 */
public final class ToolkitUrls {

    private ToolkitUrls() {
    }

    /**
     * @param properties add-on settings
     * @param request    the request being served; may be null when {@code public-url} is set
     * @return the toolkit root URL, without a trailing slash, or null when it cannot be told
     */
    public static String toolkitUrl(AiskillsiProperties properties, HttpServletRequest request) {
        String application = applicationUrl(properties, request);
        return application == null ? null : application + AiskillsiProperties.HOSTING_PATH;
    }

    /**
     * @param properties add-on settings
     * @param request    the request being served; may be null when {@code public-url} is set
     * @return the application's root URL, without a trailing slash, or null when it cannot be told
     */
    public static String applicationUrl(AiskillsiProperties properties, HttpServletRequest request) {
        String configured = properties.getPublicUrl() == null ? "" : properties.getPublicUrl().trim();
        if (!configured.isEmpty()) {
            return stripSlash(configured);
        }
        if (request == null) {
            return null;
        }
        String scheme = request.getScheme();
        int port = request.getServerPort();
        boolean defaultPort = port <= 0 || ("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443);
        String host = request.getServerName();
        if (host.contains(":") && !host.startsWith("[")) {
            host = "[" + host + "]";   // IPv6 literal
        }
        String contextPath = request.getContextPath() == null ? "" : request.getContextPath();
        return stripSlash(scheme + "://" + host + (defaultPort ? "" : ":" + port) + contextPath);
    }

    /**
     * @param request a request
     * @return its path below the context path
     */
    public static String pathWithinApplication(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        return contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)
                ? uri.substring(contextPath.length()) : uri;
    }

    private static String stripSlash(String url) {
        String result = url;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
