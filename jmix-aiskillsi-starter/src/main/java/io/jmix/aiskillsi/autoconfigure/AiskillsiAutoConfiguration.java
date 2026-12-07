package io.jmix.aiskillsi.autoconfigure;

import io.jmix.aiskillsi.AiskillsiConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({AiskillsiConfiguration.class})
public class AiskillsiAutoConfiguration {
}
