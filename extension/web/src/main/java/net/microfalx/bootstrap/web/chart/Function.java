package net.microfalx.bootstrap.web.chart;

import lombok.Data;
import lombok.ToString;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static net.microfalx.lang.ArgumentUtils.requireNonNull;
import static net.microfalx.lang.TextUtils.insertSpaces;

@Data
@ToString
@JsonSerialize(using = Function.FunctionSerializer.class)
public class Function {

    private Collection<String> arguments = Collections.emptyList();
    private String body;
    private String name;

    public static Function name(String name) {
        requireNonNull(name);
        return new Function().setName(name);
    }

    public static Function body(String body) {
        requireNonNull(body);
        return new Function().setBody(body);
    }

    public static Function body(String body, String... argumentNames) {
        requireNonNull(body);
        return new Function().setBody(body).setArguments(Arrays.asList(argumentNames));
    }

    public static class Tooltip {

        public static Function formatTimestamp() {
            return Function.name("Chart.Tooltip.formatTimestamp");
        }

        public static Function formatDuration() {
            return Function.name("Chart.Tooltip.formatDuration");
        }

        public static Function formatNoTitle() {
            return Function.name("Chart.Tooltip.formatNoTitle");
        }
    }

    public static class Color {

        public static Function negativeValue() {
            return Function.name("Chart.Color.negativeValues");
        }
    }

    public static class FunctionSerializer extends ValueSerializer<Function> {

        @Override
        public void serialize(Function value, JsonGenerator gen, SerializationContext serializers) {
            StringBuilder builder = new StringBuilder();
            int indent = 0;
            if (value.name != null) {
                builder.append(value.name);
            } else {
                indent = 8;
                builder.append("function(");
                if (!value.arguments.isEmpty()) {
                    builder.append(String.join(", ", value.arguments));
                }
                builder.append(") {\n");
                builder.append(insertSpaces(value.body, 2, true));
                builder.append("\n}");
            }
            String text = indent > 0 ? insertSpaces(builder.toString(), 8) : builder.toString();
            gen.writeString(text);
        }
    }

}
