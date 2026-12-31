package io.smallrye.openapi.runtime.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.hyperfoil.tools.jjq.value.JqArray;
import io.hyperfoil.tools.jjq.value.JqObject;
import io.hyperfoil.tools.jjq.value.JqValue;
import io.smallrye.openapi.api.OpenApiConfig;
import io.smallrye.openapi.api.SmallRyeOpenAPI;
import io.smallrye.openapi.runtime.OpenApiRuntimeException;

@EnabledForJreRange(min = JRE.JAVA_22, disabledReason = "jjq requires Java 22")
class JqJsonIOTest extends JsonIOTest<JqValue, JqArray, JqObject, JqArray.ArrayBuilder, JqObject.Builder> {

    @BeforeEach
    void setup() {
        super.target = new JqJsonIO(OpenApiConfig.fromConfig(ConfigProvider.getConfig()));
    }

    @Test
    void testYamlNumericKeysAndPlainScalarsAreReadAsJson() {
        String input = ""
                + "responses:\n"
                + "  200:\n"
                + "    description: on\n"
                + "  404:\n"
                + "    description: 2024-01-31\n"
                + "ratio: 1.5\n"
                + "flag: true\n"
                + "nothing: ~\n";

        JqObject value = (JqObject) target.fromString(input, Format.YAML);
        JqObject responses = target.getObject(value, "responses").orElseThrow();

        assertEquals("on", target.getString(target.getObject(responses, "200").orElseThrow(), "description"));
        assertEquals("2024-01-31", target.getString(target.getObject(responses, "404").orElseThrow(), "description"));
        assertEquals(new BigDecimal("1.5"), target.getJsonBigDecimal(value, "ratio"));
        assertEquals(Boolean.TRUE, target.getJsonBoolean(value, "flag"));
        assertTrue(target.isNull(target.getValue(value, "nothing")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "12:30:45", "12:30", "0123", "0x1F", "1_000", ".inf", "!custom text" })
    void testYamlNonDecimalScalarsAreReadAsStrings(String scalar) {
        JqObject value = (JqObject) target.fromString("v: " + scalar, Format.YAML);

        assertTrue(target.isString(target.getValue(value, "v")));
        assertEquals(scalar.replace("!custom ", ""), target.getJsonString(value, "v"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "1.10", "0123", "12:30", "true", "null" })
    void testYamlKeysRetainSourceText(String key) {
        JqObject value = (JqObject) target.fromString(key + ": x", Format.YAML);

        assertEquals(Set.of(key), Set.copyOf(value.keys()));
    }

    @Test
    void testYamlUnquotedVersionRetainsSourceText() {
        String input = "openapi: 3.1.0\ninfo:\n  title: Test\n  version: 1.0\npaths: {}\n";

        SmallRyeOpenAPI result = SmallRyeOpenAPI.builder()
                .withJsonProvider(SmallRyeOpenAPI.JsonProvider.JJQ)
                .withCustomStaticFile(() -> new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)))
                .enableAnnotationScan(false)
                .enableStandardStaticFiles(false)
                .build();

        assertEquals("1.0", result.model().getInfo().getVersion());
    }

    @Test
    void testYamlAliasesAndMergeKeys() {
        String input = ""
                + "a: &a {k: 1, j: 9}\n"
                + "b: &b {k: 5, l: 6}\n"
                + "c:\n"
                + "  <<: [*a, *b]\n"
                + "  j: 2\n"
                + "d: [*a, *a]\n";
        String expected = "{\"a\":{\"k\":1,\"j\":9},\"b\":{\"k\":5,\"l\":6},\"c\":{\"k\":1,\"j\":2,\"l\":6},"
                + "\"d\":[{\"k\":1,\"j\":9},{\"k\":1,\"j\":9}]}";

        assertEquals(target.fromString(expected, Format.JSON), target.fromString(input, Format.YAML));
    }

    @ParameterizedTest
    @ValueSource(strings = { "a: &a [*a]", "a: &a {b: *a}", "[1, 2]: x", "<<: x" })
    void testUnsupportedYamlFailsWithRuntimeException(String input) {
        assertThrows(OpenApiRuntimeException.class, () -> target.fromString(input, Format.YAML));
    }

    @Test
    void testWholeDecimalsAreWrittenToYamlWithoutTags() {
        JqValue value = target.fromString("{\"a\":1.0,\"b\":1E+2,\"c\":1.5}", Format.JSON);

        assertEquals("a: 1\nb: 100\nc: 1.5\n", target.toString(value, Format.YAML));
    }

    @Test
    void testYamlRoundTrip() {
        String input = ""
                + "openapi: 3.1.0\n"
                + "paths:\n"
                + "  /items:\n"
                + "    get:\n"
                + "      tags:\n"
                + "      - a\n"
                + "      - 'true'\n"
                + "      responses:\n"
                + "        '200':\n"
                + "          description: Multi\\nline\n"
                + "      deprecated: false\n"
                + "      limit: 5\n";

        JqValue original = target.fromString(input, Format.YAML);
        String written = target.toString(original, Format.YAML);
        JqValue reread = target.fromString(written, Format.YAML);

        assertEquals(original, reread);
        assertFalse(written.contains("!!"), written);
    }

    @Test
    void testJsonRoundTripPreservesKeyOrderAndPrecision() {
        String input = "{\"z\":1,\"a\":3.141592653589793238462643383279,\"m\":[true,null,\"s\"]}";

        JqValue original = target.fromString(input, Format.JSON);
        JqValue reread = target.fromString(target.toString(original, Format.JSON), Format.JSON);

        assertEquals(original, reread);
        assertEquals(List.of("z", "a", "m"), List.copyOf(((JqObject) reread).keys()));
        assertEquals(new BigDecimal("3.141592653589793238462643383279"), target.getJsonBigDecimal((JqObject) reread, "a"));
    }

    @Test
    void testFromJsonNumberTypes() {
        JqObject value = (JqObject) target.fromString("{\"i\":12,\"l\":12345678901,\"d\":1.5,\"s\":\"1\"}", Format.JSON);

        assertEquals(12, target.fromJson(target.getValue(value, "i")));
        assertEquals(12345678901L, target.fromJson(target.getValue(value, "l")));
        assertEquals(new BigDecimal("1.5"), target.fromJson(target.getValue(value, "d")));
        assertEquals(Integer.valueOf(12), target.getJsonInt(value, "i"));
        assertEquals(null, target.getJsonInt(value, "d"));
        assertEquals(null, target.getJsonInt(value, "s"));
    }

    @Test
    void testToJsonConvertsJavaTypes() {
        JqValue json = target.toJson(Map.of("list", List.of(1, 2L, "three", 4.5d, 'c', true))).orElseThrow();
        Object java = target.fromJson(json);

        assertEquals(Map.of("list", List.of(1, 2, "three", new BigDecimal("4.5"), "c", true)), java);
    }

    @Test
    void testInvalidDocumentFailsWithRuntimeException() {
        assertThrows(OpenApiRuntimeException.class, () -> target.fromString("{ not json", Format.JSON));
        assertThrows(OpenApiRuntimeException.class, () -> target.fromString("key: [unclosed", Format.YAML));
    }

    @Test
    void testExplicitProviderGeneratesDocumentInBothFormats() {
        SmallRyeOpenAPI result = SmallRyeOpenAPI.builder()
                .withJsonProvider(SmallRyeOpenAPI.JsonProvider.JJQ)
                .withCustomStaticFile(() -> getClass().getResourceAsStream("_everything.yaml"))
                .enableAnnotationScan(false)
                .enableStandardStaticFiles(false)
                .build();

        assertInstanceOf(String.class, result.toJSON());
        assertTrue(result.toJSON().contains("\"openapi\""), result.toJSON());
        assertTrue(result.toYAML().startsWith("openapi:"), result.toYAML());
    }
}
