package io.jmix.aiskillsi;

import io.jmix.core.annotation.JmixModule;
import io.jmix.core.impl.scanning.AnnotationScanMetadataReaderFactory;
import io.jmix.flowui.FlowuiConfiguration;
import io.jmix.flowui.sys.ViewControllersConfiguration;
import io.jmix.security.SecurityConfiguration;
import io.jmix.securityflowui.SecurityFlowuiConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.Collections;

/**
 * Jmix module configuration of the jmix-aiskillsi add-on: the "Skills for AI agents" dialog and
 * view, which tell users how to install the Jmix agent toolkit into their projects.
 */
@Configuration
@ComponentScan
@ConfigurationPropertiesScan
@JmixModule(dependsOn = {SecurityConfiguration.class, FlowuiConfiguration.class, SecurityFlowuiConfiguration.class})
@PropertySource(name = "io.jmix.aiskillsi", value = "classpath:/io/jmix/aiskillsi/module.properties")
public class AiskillsiConfiguration {

    @Bean("aiskillsi_AiskillsiViewControllers")
    public ViewControllersConfiguration screens(final ApplicationContext applicationContext,
                                                final AnnotationScanMetadataReaderFactory metadataReaderFactory) {
        final ViewControllersConfiguration viewControllers
                = new ViewControllersConfiguration(applicationContext, metadataReaderFactory);
        viewControllers.setBasePackages(Collections.singletonList("io.jmix.aiskillsi"));
        return viewControllers;
    }
}
