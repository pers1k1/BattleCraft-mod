package com.persiki84.battlecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public final class ResourcesTest {
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:[0-9]+[$])?[sdif]");

    private static JsonObject resource(String name) throws IOException {
        var stream = ResourcesTest.class.getResourceAsStream("/assets/" + name + ".json");
        assertNotNull(name, stream);
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static List<String> arguments(String value) {
        return PLACEHOLDER.matcher(value).results().map(MatchResult::group).sorted().toList();
    }

    @Test
    public void translationsAgreeOnKeysAndSubstitutions() throws IOException {
        for (String id : List.of("airdrop", "battlecraft", "capturepoints", "combattimer", "dmgndctr", "immortality",
                "itemmodifiers", "killreward", "knockdown", "minimap", "quarrymod", "sellmod", "zones")) {
            JsonObject en = resource(id + "/lang/en_us");
            JsonObject ru = resource(id + "/lang/ru_ru");
            assertEquals(id, en.keySet(), ru.keySet());
            for (String key : en.keySet()) {
                assertEquals(key, arguments(en.get(key).getAsString()), arguments(ru.get(key).getAsString()));
            }
        }
    }

    @Test
    public void paneKeepsSeparateSceneAndRimSamplers() throws IOException {
        var spec = resource("battlecraft/shaders/core/ui_pane");
        var samplers = spec.getAsJsonArray("samplers");
        assertEquals(2, samplers.size());
        for (int i = 0; i < samplers.size(); i++) {
            assertEquals("Sampler" + i, samplers.get(i).getAsJsonObject().get("name").getAsString());
        }
        var required = new java.util.HashSet<>(List.of("PaneDetail", "PaneLift"));
        for (var entry : spec.getAsJsonArray("uniforms")) {
            var uniform = entry.getAsJsonObject();
            if (!required.remove(uniform.get("name").getAsString())) continue;
            assertEquals("float", uniform.get("type").getAsString());
            assertEquals(0.0f, uniform.getAsJsonArray("values").get(0).getAsFloat(), 0.0f);
        }
        assertTrue("Missing uniforms " + required, required.isEmpty());
    }

    @Test
    public void glassCoverageSurvivesIntermediateBuffers() throws IOException {
        for (String name : List.of("ui_pane", "ui_glass_control")) {
            JsonObject blend = resource("battlecraft/shaders/core/" + name).getAsJsonObject("blend");
            assertEquals("srcalpha", blend.get("srcrgb").getAsString());
            assertEquals("1-srcalpha", blend.get("dstrgb").getAsString());
            assertEquals("one", blend.get("srcalpha").getAsString());
            assertEquals("1-srcalpha", blend.get("dstalpha").getAsString());
        }
    }
}
