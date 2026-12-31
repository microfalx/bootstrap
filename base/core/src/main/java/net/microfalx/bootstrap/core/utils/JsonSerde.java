package net.microfalx.bootstrap.core.utils;

import net.microfalx.lang.StringUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Additional serilizers/deserializes for Jackson.
 */
public class JsonSerde {

    public static class SystemZoneLocalDateTimeSerializer extends ValueSerializer<LocalDateTime> {

        @Override
        public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext serializers) {
            if (value == null) {
                gen.writeNull();
            } else {
                ZonedDateTime zoned = value.atZone(ZoneId.systemDefault());
                // ISO format with zone (recommended)
                gen.writeString(zoned.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            }
        }
    }

    public static class SystemZoneLocalDateTimeDeserializer extends ValueDeserializer<LocalDateTime> {

        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) {
            String text = p.getString();
            if (StringUtils.isEmpty(text)) return null;
            // Parse as OffsetDateTime (safer than ZonedDateTime for JSON)
            OffsetDateTime odt = OffsetDateTime.parse(text, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        }
    }
}
