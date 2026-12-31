package net.microfalx.bootstrap.web.util;

import net.microfalx.bootstrap.core.utils.JsonSerde;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;

@Configuration
public class JsonConfiguration {

    @Bean
    public JsonMapperBuilderCustomizer jsonCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule();
            module.addSerializer(LocalDateTime.class, new JsonSerde.SystemZoneLocalDateTimeSerializer());
            module.addDeserializer(LocalDateTime.class, new JsonSerde.SystemZoneLocalDateTimeDeserializer());
            builder.addModule(module);
        };
    }
}
