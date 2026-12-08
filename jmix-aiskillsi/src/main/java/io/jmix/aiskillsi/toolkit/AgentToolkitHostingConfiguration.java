package io.jmix.aiskillsi.toolkit;

import io.jmix.aiskillsi.AiskillsiProperties;
import io.jmix.core.JmixSecurityFilterChainOrder;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Serves the agent toolkit under {@link AiskillsiProperties#HOSTING_PATH}: the servlet, and a security chain
 * that lets anyone fetch it — the install commands run in a developer's terminal, which has no session. The
 * toolkit is public (github.com/jmix-framework/jmix-agent-toolkit), so nothing is exposed that is not already.
 * The chain matches only that path and comes before the Jmix / Vaadin catch-all chains.
 */
@Configuration
public class AgentToolkitHostingConfiguration {

    /**
     * Order of the toolkit chain: before Jmix's {@code CUSTOM} slot used by application chains.
     */
    public static final int ORDER = JmixSecurityFilterChainOrder.CUSTOM - 20;

    @Bean("aiskillsi_AgentToolkitServlet")
    ServletRegistrationBean<AgentToolkitServlet> aiskillsiAgentToolkitServlet(AgentToolkit toolkit,
                                                                             AiskillsiProperties properties) {
        ServletRegistrationBean<AgentToolkitServlet> registration = new ServletRegistrationBean<>(
                new AgentToolkitServlet(toolkit, properties), AiskillsiProperties.HOSTING_PATH + "/*");
        registration.setName("aiskillsi_AgentToolkitServlet");
        return registration;
    }

    @Bean("aiskillsi_AgentToolkitSecurityFilterChain")
    @Order(ORDER)
    SecurityFilterChain aiskillsiAgentToolkitFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher(toolkitRequestMatcher())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    /**
     * Matches {@link AiskillsiProperties#HOSTING_PATH} and everything below it (app-relative).
     *
     * @return the matcher
     */
    static RequestMatcher toolkitRequestMatcher() {
        String root = AiskillsiProperties.HOSTING_PATH;
        return request -> {
            String path = ToolkitUrls.pathWithinApplication(request);
            return path.equals(root) || path.startsWith(root + "/");
        };
    }
}
