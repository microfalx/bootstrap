package net.microfalx.bootstrap.model;

import net.microfalx.bootstrap.core.utils.Json;
import net.microfalx.resource.MemoryResource;
import net.microfalx.resource.Resource;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.databind.*;

import java.io.IOException;

/**
 * Various serializers and deserializers for JSON content using the Jackson library.
 */
public class JsonSerde {

    private static class ResourceSerializer extends ValueSerializer<Resource> {

        @Override
        public void serialize(Resource resource, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            try {
                gen.writeBinaryProperty("content", resource.loadAsBytes());
                gen.writeStringProperty("fileName", resource.getFileName());
                gen.writeNumberProperty("lastModified", resource.lastModified());
            } catch (IOException e) {
                throw JacksonIOException.construct(e, gen);
            }
            gen.writeEndObject();
        }
    }

    private static class ResourceDeserializer extends ValueDeserializer<Resource> {

        @Override
        public Resource deserialize(JsonParser p, DeserializationContext ctxt) {
            JsonNode node = ctxt.readTree(p);
            byte[] content = node.get("content").binaryValue();
            String fileName = node.get("fileName").asString();
            long lastModified = node.get("lastModified").asLong();
            return MemoryResource.create(content, fileName, lastModified);
        }
    }

    static void initialize() {
        Json.registerSerde(Resource.class, new ResourceSerializer(), new ResourceDeserializer());
    }

}
