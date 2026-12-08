package io.jmix.aiskillsi;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Every translation (the locales of github.com/jmix-framework/jmix-translations) has exactly the English keys,
 * and keeps the placeholders of the formatted message.
 */
class MessagesCompletenessTest {

    private static final String BASE = "classpath:io/jmix/aiskillsi/";

    private static Properties load(Resource resource) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    @Test
    void everyLocaleHasEveryKey() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Properties english = load(resolver.getResource(BASE + "messages.properties"));
        Resource[] translations = resolver.getResources("classpath*:io/jmix/aiskillsi/messages_*.properties");

        assertThat(translations).extracting(Resource::getFilename).contains(
                "messages_ar.properties", "messages_ckb.properties", "messages_cs.properties", "messages_da.properties",
                "messages_de.properties", "messages_el.properties", "messages_es.properties", "messages_fr.properties",
                "messages_it.properties", "messages_nl.properties", "messages_pt_BR.properties", "messages_ro.properties",
                "messages_ru.properties", "messages_tr.properties", "messages_zh_CN.properties", "messages_zh_TW.properties");
        for (Resource translation : translations) {
            Properties messages = load(translation);
            assertThat(messages.stringPropertyNames()).as(translation.getFilename())
                    .containsExactlyInAnyOrderElementsOf(english.stringPropertyNames());
            String served = messages.getProperty("io.jmix.aiskillsi.component/agentSkills.served");
            assertThat(String.format(served, "c2c73bd965", 24)).as(translation.getFilename())
                    .contains("c2c73bd965").contains("24");
            messages.forEach((key, value) -> assertThat(value.toString()).as(translation.getFilename() + " " + key)
                    .isNotBlank().doesNotContain("�"));
        }
    }
}
