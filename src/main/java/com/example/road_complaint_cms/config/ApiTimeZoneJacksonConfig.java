package com.example.road_complaint_cms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

@Configuration
public class ApiTimeZoneJacksonConfig {
    @Bean
    public JacksonModule apiTimeZoneModule(@Value("${app.api.time-zone:}") String configuredZone) {
        ZoneId apiZone = configuredZone == null || configuredZone.isBlank()
                ? ZoneId.systemDefault()
                : ZoneId.of(configuredZone.trim());

        SimpleModule module = new SimpleModule("ApiTimeZoneModule");
        module.addSerializer(LocalDateTime.class, new UtcToApiZoneSerializer(apiZone));
        module.addDeserializer(LocalDateTime.class, new ApiZoneToUtcDeserializer(apiZone));
        return module;
    }

    static LocalDateTime utcToZone(LocalDateTime utc, ZoneId zone) {
        return utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDateTime();
    }

    static LocalDateTime zoneToUtc(LocalDateTime local, ZoneId zone) {
        return local.atZone(zone).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    static final class UtcToApiZoneSerializer extends ValueSerializer<LocalDateTime> {
        private final ZoneId apiZone;

        UtcToApiZoneSerializer(ZoneId apiZone) {
            this.apiZone = apiZone;
        }

        @Override
        public void serialize(LocalDateTime value, JsonGenerator generator, SerializationContext context) {
            LocalDateTimeSerializer.INSTANCE.serialize(utcToZone(value, apiZone), generator, context);
        }

        @Override
        public Class<?> handledType() {
            return LocalDateTime.class;
        }
    }

    static final class ApiZoneToUtcDeserializer extends ValueDeserializer<LocalDateTime> {
        private final ZoneId apiZone;

        ApiZoneToUtcDeserializer(ZoneId apiZone) {
            this.apiZone = apiZone;
        }

        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) {
            LocalDateTime local = LocalDateTimeDeserializer.INSTANCE.deserialize(parser, context);
            return local == null ? null : zoneToUtc(local, apiZone);
        }

        @Override
        public Class<?> handledType() {
            return LocalDateTime.class;
        }
    }
}
