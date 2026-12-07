package io.jmix.aiskillsi;

import io.jmix.aiskillsi.test_support.FullAccessRole;
import io.jmix.core.annotation.JmixModule;
import io.jmix.core.security.InMemoryUserRepository;
import io.jmix.core.security.UserRepository;
import io.jmix.eclipselink.EclipselinkConfiguration;
import io.jmix.security.role.RoleGrantedAuthorityUtils;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.sql.DataSource;

/**
 * Test application of the add-on: an in-memory HSQL main store (any Jmix web application has
 * one) and an in-memory user repository.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@Import({AiskillsiConfiguration.class})
@PropertySource("classpath:/io/jmix/aiskillsi/test-app.properties")
@JmixModule(id = "io.jmix.aiskillsi.test", dependsOn = {AiskillsiConfiguration.class, EclipselinkConfiguration.class})
public class AiskillsiTestConfiguration {

    @Bean
    @Primary
    DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
                .generateUniqueName(true)
                .setType(EmbeddedDatabaseType.HSQL)
                .build();
    }

    @Bean
    @Primary
    UserRepository userRepository(RoleGrantedAuthorityUtils roleGrantedAuthorityUtils) {
        return new InMemoryUserRepository() {
            @Override
            protected UserDetails createSystemUser() {
                return User.withUsername("system").password("{noop}")
                        .authorities(roleGrantedAuthorityUtils.createResourceRoleGrantedAuthority(FullAccessRole.CODE))
                        .build();
            }
        };
    }
}
