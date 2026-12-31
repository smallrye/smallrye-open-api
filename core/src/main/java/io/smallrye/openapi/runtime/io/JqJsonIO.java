package io.smallrye.openapi.runtime.io;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.resolver.Resolver;

import io.hyperfoil.tools.jjq.value.JqArray;
import io.hyperfoil.tools.jjq.value.JqBoolean;
import io.hyperfoil.tools.jjq.value.JqNull;
import io.hyperfoil.tools.jjq.value.JqNumber;
import io.hyperfoil.tools.jjq.value.JqObject;
import io.hyperfoil.tools.jjq.value.JqString;
import io.hyperfoil.tools.jjq.value.JqValue;
import io.hyperfoil.tools.jjq.value.JqValues;
import io.hyperfoil.tools.jjq.value.ParseOptions;
import io.smallrye.openapi.api.OpenApiConfig;
import io.smallrye.openapi.model.BaseModel;
import io.smallrye.openapi.runtime.OpenApiRuntimeException;

/**
 * {@link JsonIO} implementation using the jjq library for the JSON values and SnakeYAML to
 * read and write YAML documents.
 * <p>
 * The jjq and SnakeYAML libraries are optional dependencies. Applications select this provider by having
 * them on the classpath, where it is discovered when the provider is not otherwise specified, or by explicitly
 * selecting the JJQ provider. The jjq library requires Java 22 or later.
 * <p>
 * YAML aliases are always expanded, regardless of {@link OpenApiConfig#yamlAliasExpansionEnable()}.
 */
class JqJsonIO implements JsonIO<JqValue, JqArray, JqObject, JqArray.ArrayBuilder, JqObject.Builder> {

    private static final ParseOptions PARSE_OPTIONS = ParseOptions.defaults()
            .withDuplicatePolicy(ParseOptions.DuplicatePolicy.KEEP_LAST);

    private final LoaderOptions loaderOptions;

    /**
     * Create a new instance.
     *
     * @param config the OpenAPI configuration, which limits the size of YAML documents that are read
     */
    public JqJsonIO(OpenApiConfig config) {
        this.loaderOptions = new LoaderOptions();
        Optional.ofNullable(config.getMaximumStaticFileSize()).ifPresent(loaderOptions::setCodePointLimit);
    }

    @Override
    public boolean isArray(JqValue value) {
        return value instanceof JqArray;
    }

    @Override
    public JqArray asArray(JqValue value) {
        return (JqArray) value;
    }

    @Override
    public List<JqValue> entries(JqArray array) {
        return array.arrayValue();
    }

    @Override
    public boolean isObject(JqValue value) {
        return value instanceof JqObject;
    }

    @Override
    public JqObject asObject(JqValue value) {
        return (JqObject) value;
    }

    @Override
    public boolean hasKey(JqObject object, String key) {
        return object.has(key);
    }

    @Override
    public Set<Map.Entry<String, JqValue>> properties(JqObject object) {
        return object.entries();
    }

    @Override
    public boolean isString(JqValue value) {
        return value instanceof JqString;
    }

    @Override
    public String asString(JqValue value) {
        if (value instanceof JqString) {
            return value.stringValue();
        }
        if (value instanceof JqNumber) {
            String source = ((JqNumber) value).sourceText();
            return source != null ? source : value.toJsonString();
        }
        if (value instanceof JqBoolean) {
            return value.toJsonString();
        }
        return null;
    }

    @Override
    public boolean isBoolean(JqValue value) {
        return value instanceof JqBoolean;
    }

    @Override
    public Boolean asBoolean(JqValue value) {
        return value instanceof JqBoolean ? Boolean.valueOf(value.booleanValue()) : null;
    }

    @Override
    public boolean isNull(JqValue value) {
        return value instanceof JqNull;
    }

    @Override
    public Integer getJsonInt(JqObject object, String key) {
        return fromJson(member(object, key), Integer.class);
    }

    @Override
    public String getJsonString(JqObject object, String key) {
        return asString(member(object, key));
    }

    @Override
    public Boolean getJsonBoolean(JqObject object, String key) {
        return asBoolean(member(object, key));
    }

    @Override
    public BigDecimal getJsonBigDecimal(JqObject object, String key) {
        JqValue value = member(object, key);
        return value instanceof JqNumber ? value.decimalValue() : null;
    }

    @Override
    public JqValue getValue(JqObject object, String key) {
        return member(object, key);
    }

    @Override
    public Optional<JqArray> getArray(JqObject object, String key) {
        JqValue value = member(object, key);
        return value instanceof JqArray ? Optional.of((JqArray) value) : Optional.empty();
    }

    @Override
    public Optional<JqObject> getObject(JqObject object, String key) {
        JqValue value = member(object, key);
        return value instanceof JqObject ? Optional.of((JqObject) value) : Optional.empty();
    }

    private static JqValue member(JqObject object, String key) {
        return object.tryGet(key).orElse(null);
    }

    @Override
    public JqValue toJson(Object value, JqValue defaultValue, PropertyMapper<JqValue, JqObject.Builder> propertyMapper) {
        if (value instanceof String) {
            return JqString.of((String) value);
        } else if (value instanceof List) {
            return toJson((List<?>) value, propertyMapper);
        } else if (value instanceof Map) {
            return toJson((Map<?, ?>) value, propertyMapper);
        } else if (value instanceof Enum) {
            return JqString.of(value.toString());
        } else if (value instanceof BaseModel) {
            return toJson((BaseModel<?>) value, propertyMapper);
        } else if (value instanceof JqValue) {
            return (JqValue) value;
        } else if (value instanceof BigDecimal) {
            return JqNumber.of((BigDecimal) value);
        } else if (value instanceof BigInteger) {
            return JqNumber.of(new BigDecimal((BigInteger) value));
        } else if (value instanceof Boolean) {
            return JqBoolean.of((Boolean) value);
        } else if (value instanceof Double || value instanceof Float) {
            return toJsonFloatingPoint((Number) value);
        } else if (value instanceof Short || value instanceof Integer || value instanceof Long) {
            return JqNumber.of(((Number) value).longValue());
        } else if (value instanceof Character) {
            return JqString.of(value.toString());
        }
        return defaultValue;
    }

    private static JqValue toJsonFloatingPoint(Number value) {
        double doubleValue = value.doubleValue();

        if (Double.isFinite(doubleValue)) {
            return JqNumber.of(new BigDecimal(value.toString()));
        }

        return JqNumber.of(doubleValue);
    }

    private JqValue toJson(List<?> value, PropertyMapper<JqValue, JqObject.Builder> propertyMapper) {
        JqArray.ArrayBuilder array = createArray();

        for (Object entry : value) {
            array.add(toJson(entry, JqNull.NULL, propertyMapper));
        }

        return array.build();
    }

    private JqValue toJson(Map<?, ?> value, PropertyMapper<JqValue, JqObject.Builder> propertyMapper) {
        JqObject.Builder object = createObject();

        for (Map.Entry<?, ?> entry : value.entrySet()) {
            object.put(String.valueOf(entry.getKey()), toJson(entry.getValue(), JqNull.NULL, propertyMapper));
        }

        return object.build();
    }

    private JqValue toJson(BaseModel<?> value, PropertyMapper<JqValue, JqObject.Builder> propertyMapper) {
        Optional<JqValue> override = propertyMapper.mapObject(value);

        if (override.isPresent()) {
            return override.get();
        }

        JqObject.Builder object = createObject();

        for (Map.Entry<String, Object> entry : value.getAllProperties().entrySet()) {
            String propertyName = entry.getKey();
            Optional<JqValue> propertyOverride = propertyMapper.mapProperty(value, propertyName, entry.getValue());
            JqValue node = propertyOverride.orElseGet(() -> toJson(entry.getValue(), JqNull.NULL, propertyMapper));

            if (!(node instanceof JqNull)) {
                object.put(propertyName, node);
            }
        }

        propertyMapper.mapObject(value, object);
        return object.build();
    }

    @Override
    public Object fromJson(JqValue value) {
        if (value == null || value instanceof JqNull) {
            return null;
        }
        if (value instanceof JqString) {
            return value.stringValue();
        }
        if (value instanceof JqBoolean) {
            return Boolean.valueOf(value.booleanValue());
        }
        if (value instanceof JqNumber) {
            return fromJsonNumber((JqNumber) value);
        }
        if (value instanceof JqArray) {
            List<Object> items = new ArrayList<>();
            ((JqArray) value).forEach(entry -> items.add(fromJson(entry)));
            return items;
        }
        if (value instanceof JqObject) {
            Map<String, Object> items = new LinkedHashMap<>();
            ((JqObject) value).forEach((key, property) -> items.put(key, fromJson(property)));
            return items;
        }
        return null;
    }

    private static Object fromJsonNumber(JqNumber number) {
        if (!number.isIntegral() || number.isFloatLexed()) {
            return number.decimalValue();
        }

        BigInteger integer = number.decimalValue().toBigInteger();

        if (integer.bitLength() < Integer.SIZE) {
            return integer.intValue();
        }
        if (integer.bitLength() < Long.SIZE) {
            return integer.longValue();
        }
        return integer;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T fromJson(JqValue object, Class<T> desiredType) {
        if (object == null) {
            return null;
        }
        if (desiredType == String.class) {
            return (T) asString(object);
        }
        if (desiredType == Boolean.class) {
            return (T) asBoolean(object);
        }
        if (object instanceof JqNumber) {
            return (T) fromJsonNumber((JqNumber) object, desiredType);
        }
        return null;
    }

    private static Object fromJsonNumber(JqNumber number, Class<?> desiredType) {
        BigDecimal decimal = number.decimalValue();

        try {
            if (desiredType == BigDecimal.class) {
                return decimal;
            } else if (desiredType == Integer.class) {
                return decimal.intValueExact();
            } else if (desiredType == Long.class) {
                return decimal.longValueExact();
            } else if (desiredType == BigInteger.class) {
                return decimal.toBigIntegerExact();
            }
        } catch (ArithmeticException e) {
            return null;
        }

        return null;
    }

    @Override
    public String toString(JqValue value, Format format) {
        if (format == Format.JSON) {
            return JqValues.toPrettyJsonString(value);
        }

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);
        options.setSplitLines(false);
        options.setMaxSimpleKeyLength(1024);

        try {
            return new Yaml(options).dump(toYamlGraph(value));
        } catch (YAMLException e) {
            throw new OpenApiRuntimeException("Failed to write " + format + " stream", e);
        }
    }

    @Override
    public JqValue fromReader(Reader reader, Format format) throws IOException {
        String content = readAll(reader);

        try {
            if (format == Format.JSON) {
                return JqValues.parseStrict(content, PARSE_OPTIONS);
            }
            return fromYaml(newYamlLoader().compose(new StringReader(content)), new HashSet<>());
        } catch (IllegalArgumentException | YAMLException e) {
            throw new OpenApiRuntimeException("Failed to read " + format + " stream", e);
        }
    }

    private static String readAll(Reader reader) throws IOException {
        StringBuilder content = new StringBuilder();
        char[] buffer = new char[8192];
        int read;

        while ((read = reader.read(buffer)) != -1) {
            content.append(buffer, 0, read);
        }

        return content.toString();
    }

    private Yaml newYamlLoader() {
        DumperOptions dumperOptions = new DumperOptions();
        return new Yaml(new SafeConstructor(loaderOptions), new Representer(dumperOptions), dumperOptions, loaderOptions,
                new JsonCompatibleResolver());
    }

    private static Object toYamlGraph(JqValue value) {
        if (value instanceof JqObject) {
            Map<String, Object> map = new LinkedHashMap<>();
            ((JqObject) value).forEach((key, property) -> map.put(key, toYamlGraph(property)));
            return map;
        }
        if (value instanceof JqArray) {
            List<Object> list = new ArrayList<>();
            ((JqArray) value).forEach(entry -> list.add(toYamlGraph(entry)));
            return list;
        }
        if (value instanceof JqString) {
            return value.stringValue();
        }
        if (value instanceof JqBoolean) {
            return Boolean.valueOf(value.booleanValue());
        }
        if (value instanceof JqNumber) {
            BigDecimal number = value.decimalValue();
            return number.scale() == 0 ? number.toBigInteger() : number;
        }
        return null;
    }

    /**
     * Converts the YAML nodes directly, rather than the Java objects constructed from them, so that
     * mapping keys and numbers retain the text used in the document.
     */
    private static JqValue fromYaml(Node node, Set<Node> parents) {
        if (node == null) {
            return JqNull.NULL;
        }
        if (node instanceof ScalarNode) {
            return fromYamlScalar((ScalarNode) node);
        }
        if (!parents.add(node)) {
            throw new YAMLException("Recursive aliases are not supported" + node.getStartMark());
        }

        JqValue value;

        if (node instanceof SequenceNode) {
            JqArray.ArrayBuilder array = JqArray.arrayBuilder();
            ((SequenceNode) node).getValue().forEach(entry -> array.add(fromYaml(entry, parents)));
            value = array.build();
        } else {
            value = fromYamlMapping((MappingNode) node, parents);
        }

        parents.remove(node);
        return value;
    }

    private static JqValue fromYamlScalar(ScalarNode node) {
        String text = node.getValue();

        if (Tag.NULL.equals(node.getTag())) {
            return JqNull.NULL;
        }
        if (Tag.BOOL.equals(node.getTag())) {
            return JqBoolean.of(Boolean.parseBoolean(text));
        }
        if (Tag.INT.equals(node.getTag()) || Tag.FLOAT.equals(node.getTag())) {
            return JqNumber.of(new BigDecimal(text), Tag.FLOAT.equals(node.getTag())).withSourceText(text);
        }
        return JqString.of(text);
    }

    private static JqObject fromYamlMapping(MappingNode node, Set<Node> parents) {
        Map<String, JqValue> merged = new LinkedHashMap<>();
        Map<String, JqValue> declared = new LinkedHashMap<>();

        for (NodeTuple entry : node.getValue()) {
            if (!(entry.getKeyNode() instanceof ScalarNode)) {
                throw new YAMLException("Mapping keys must be scalars" + entry.getKeyNode().getStartMark());
            }

            JqValue value = fromYaml(entry.getValueNode(), parents);

            if (Tag.MERGE.equals(entry.getKeyNode().getTag())) {
                merge(merged, value);
            } else {
                declared.put(((ScalarNode) entry.getKeyNode()).getValue(), value);
            }
        }

        merged.putAll(declared);
        JqObject.Builder object = JqObject.builder();
        merged.forEach(object::put);
        return object.build();
    }

    private static void merge(Map<String, JqValue> target, JqValue source) {
        if (source instanceof JqObject) {
            ((JqObject) source).forEach(target::putIfAbsent);
        } else if (source instanceof JqArray) {
            ((JqArray) source).forEach(entry -> merge(target, entry));
        } else {
            throw new YAMLException("Merge key value must be a mapping or a sequence of mappings");
        }
    }

    @Override
    public JqArray.ArrayBuilder createArray() {
        return JqArray.arrayBuilder();
    }

    @Override
    public void add(JqArray.ArrayBuilder array, JqValue value) {
        array.add(value);
    }

    @Override
    public JqArray buildArray(JqArray.ArrayBuilder array) {
        return array.build();
    }

    @Override
    public JqObject.Builder createObject() {
        return JqObject.builder();
    }

    @Override
    public void set(JqObject.Builder object, String key, JqValue value) {
        object.put(key, value);
    }

    @Override
    public void setAll(JqObject.Builder object, JqObject valueSource) {
        object.putAll(valueSource);
    }

    @Override
    public JqObject buildObject(JqObject.Builder object) {
        return object.build();
    }

    @Override
    public JqValue nullValue() {
        return JqNull.NULL;
    }

    /**
     * Resolves plain YAML scalars the way a JSON document would be read. Only {@code true} and
     * {@code false} are booleans (not {@code yes}, {@code no}, {@code on} or {@code off}), only
     * decimal values are numbers (not {@code 0123}, {@code 0x1F} or {@code 12:30:45}), and values
     * that look like timestamps remain strings.
     */
    private static class JsonCompatibleResolver extends Resolver {
        private static final Pattern BOOL = Pattern.compile("^(?:true|True|TRUE|false|False|FALSE)$");
        private static final Pattern INTEGER = Pattern.compile("^[-+]?(?:0|[1-9][0-9]*)$");
        private static final Pattern DECIMAL = Pattern
                .compile("^[-+]?(?:(?:0|[1-9][0-9]*)(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][-+]?[0-9]+)?$");

        @Override
        protected void addImplicitResolvers() {
            addImplicitResolver(Tag.BOOL, BOOL, "tTfF");
            addImplicitResolver(Tag.INT, INTEGER, "-+0123456789");
            addImplicitResolver(Tag.FLOAT, DECIMAL, "-+0123456789.");
            addImplicitResolver(Tag.MERGE, MERGE, "<");
            addImplicitResolver(Tag.NULL, NULL, "~nN\0");
            addImplicitResolver(Tag.NULL, EMPTY, null);
        }
    }
}
