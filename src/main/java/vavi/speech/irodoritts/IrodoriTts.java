/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.speech.irodoritts;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;

import static java.lang.System.getLogger;


/**
 * Irodori-TTS.
 * <p>
 * uses the gradio api of {@code gradio_app.py} (v5) in Irodori-TTS.
 * <p>
 * system property:
 * <li>{@code vavi.speech.irodoritts.url} ... the gradio server url, default is {@code http://127.0.0.1:7860}</li>
 * <li>{@code vavi.speech.irodoritts.refAudio} ... reference audio file path (wav, mp3, ...) for the voice {@link Voice#REFERENCE}</li>
 * <li>{@code vavi.speech.irodoritts.voiceCaption} ... description of the speaker for the voice {@link Voice#CAPTION}</li>
 * <li>{@code vavi.speech.irodoritts.styleCaption} ... description of the speaking style (optional, for any voice)</li>
 * <li>{@code vavi.speech.irodoritts.seed} ... seed (optional), default is random</li>
 * <p/>
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-24 nsano initial version <br>
 * @see "https://github.com/Aratako/Irodori-TTS"
 */
public class IrodoriTts implements Closeable {

    private static final Logger logger = getLogger(IrodoriTts.class.getName());

    /** rest response parser */
    private static final Gson gson = new GsonBuilder().serializeNulls().create();

    private static final String API = "gradio_api";

    // labels of the controls on the gradio page.
    // the api takes positional arguments only, so positions are looked up by those.
    private static final String TEXT = "Text";
    private static final String SPEAKER = "Speaker";
    private static final String VOICE_CAPTION = "Voice caption";
    private static final String REFERENCE_AUDIO = "Reference audio (one or several clips, concatenated in this order)";
    private static final String STYLE_CAPTION = "Style caption (optional)";
    private static final String DURATION_SCALE = "Duration scale";
    private static final String SEED = "Seed";

    /** a voice is a "speaker source" of Irodori-TTS */
    public enum Voice {
        /** clones the reference audio */
        REFERENCE("reference"),
        /** a voice described by the voice caption */
        CAPTION("voice_caption"),
        /** a voice the model picks */
        NONE("none");
        /** value of the "Speaker" control */
        final String id;
        Voice(String id) {
            this.id = id;
        }
        /** @return name for users */
        public String getName() {
            return name().toLowerCase();
        }
    }

    /** rest client */
    private final Client client;

    /** rest target */
    private final WebTarget target;

    /** parameters of the "generate" api, in order */
    private final JsonArray parameters;

    /** uploaded reference audio (path on the server) */
    private String uploaded;

    private final String refAudio = System.getProperty("vavi.speech.irodoritts.refAudio", "");
    private final String voiceCaption = System.getProperty("vavi.speech.irodoritts.voiceCaption", "");
    private final String styleCaption = System.getProperty("vavi.speech.irodoritts.styleCaption", "");
    private final String seed = System.getProperty("vavi.speech.irodoritts.seed", "");

    /** server url */
    private static String getUrl() {
        String url = System.getProperty("vavi.speech.irodoritts.url", "");
        return url.isEmpty() ? "http://127.0.0.1:7860" : url;
    }

    /** @throws IllegalStateException server is not available */
    public IrodoriTts() {
        this(getUrl());
    }

    /** @throws IllegalStateException server is not available */
    public IrodoriTts(String url) {
        client = ClientBuilder.newBuilder().connectTimeout(3, TimeUnit.SECONDS).build();
        try {
logger.log(Level.DEBUG, "url: " + url);
            target = client.target(url);
            // 7860 is the default port for any gradio application, so make sure what is running
            String info = target.path(API).path("info").request().get(String.class);
            parameters = gson.fromJson(info, JsonObject.class)
                    .getAsJsonObject("named_endpoints")
                    .getAsJsonObject("/generate")
                    .getAsJsonArray("parameters");
            Set<String> labels = new HashSet<>();
            parameters.forEach(p -> labels.add(getLabel(p)));
            for (String label : new String[] {TEXT, SPEAKER, VOICE_CAPTION, REFERENCE_AUDIO, STYLE_CAPTION, DURATION_SCALE, SEED}) {
                if (!labels.contains(label)) throw new IllegalStateException("unsupported api, no parameter: " + label);
            }
        } catch (Exception e) {
            client.close();
            throw new IllegalStateException("Irodori-TTS is not available at " + url, e);
        }
    }

    @Override
    public void close() throws IOException {
        client.close();
    }

    /** @return the voice suitable for the current system properties */
    public Voice getDefaultVoice() {
        if (!refAudio.isEmpty()) return Voice.REFERENCE;
        else if (!voiceCaption.isEmpty()) return Voice.CAPTION;
        else return Voice.NONE;
    }

    /** */
    private static String getLabel(JsonElement parameter) {
        return parameter.getAsJsonObject().get("label").getAsString();
    }

    /** gradio representation of a file on the server */
    private static JsonObject fileData(String path) {
        JsonObject meta = new JsonObject();
        meta.addProperty("_type", "gradio.FileData");
        JsonObject file = new JsonObject();
        file.addProperty("path", path);
        file.add("meta", meta);
        return file;
    }

    /**
     * Uploads the reference audio (once).
     * @return path on the server
     */
    private synchronized String uploadReference() throws IOException {
        if (uploaded == null) {
            if (refAudio.isEmpty()) throw new IOException("system property vavi.speech.irodoritts.refAudio is not set");
            Path path = Path.of(refAudio);
            if (!Files.exists(path)) throw new IOException("reference audio not found: " + refAudio);

            String boundary = "----vavi" + UUID.randomUUID().toString().replace("-", "");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.writeBytes(("--" + boundary + "\r\n" +
                    "Content-Disposition: form-data; name=\"files\"; filename=\"" + path.getFileName() + "\"\r\n" +
                    "Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            baos.writeBytes(Files.readAllBytes(path));
            baos.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            String response = target.path(API).path("upload").request().post(
                    Entity.entity(baos.toByteArray(), MediaType.MULTIPART_FORM_DATA + "; boundary=" + boundary), String.class);
            uploaded = gson.fromJson(response, JsonArray.class).get(0).getAsString();
logger.log(Level.DEBUG, "uploaded: " + path + " -> " + uploaded);
        }
        return uploaded;
    }

    /** creates arguments for the "generate" api, controls not specified here are left at those defaults */
    private JsonArray createArguments(String text, Voice voice, float speed) throws IOException {
        Map<String, JsonElement> values = new HashMap<>();
        values.put(TEXT, new JsonPrimitive(text));
        values.put(SPEAKER, new JsonPrimitive(voice.id));
        values.put(STYLE_CAPTION, new JsonPrimitive(styleCaption));
        values.put(SEED, new JsonPrimitive(seed));
        // longer duration means slower
        values.put(DURATION_SCALE, new JsonPrimitive(speed > 0 ? Math.clamp(1 / speed, 0.5f, 2f) : 1f));
        switch (voice) {
        case REFERENCE -> {
            JsonArray files = new JsonArray();
            files.add(fileData(uploadReference()));
            values.put(REFERENCE_AUDIO, files);
        }
        case CAPTION -> {
            if (voiceCaption.isEmpty()) throw new IOException("system property vavi.speech.irodoritts.voiceCaption is not set");
            values.put(VOICE_CAPTION, new JsonPrimitive(voiceCaption));
        }
        case NONE -> {}
        }

        JsonArray arguments = new JsonArray();
        for (JsonElement p : parameters) {
            JsonElement value = values.get(getLabel(p));
            if (value == null) value = p.getAsJsonObject().get("parameter_default");
            arguments.add(value == null ? JsonNull.INSTANCE : value);
        }
        return arguments;
    }

    /**
     * Waits for the result, sent as server-sent events.
     * @return outputs of the api
     */
    private JsonArray waitResult(String eventId) throws IOException {
        try (InputStream is = target.path(API).path("call/generate").path(eventId).request().get(InputStream.class);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String event = "";
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("event:")) {
                    event = line.substring("event:".length()).trim();
                } else if (line.startsWith("data:")) {
                    String data = line.substring("data:".length()).trim();
                    switch (event) {
                    case "complete" -> { return gson.fromJson(data, JsonArray.class); }
                    // gradio hides the reason (data is null) in general
                    case "error" -> throw new IOException("generation failed, see the server log: " + data);
                    default -> logger.log(Level.TRACE, event + ": " + data);
                    }
                }
            }
        }
        throw new IOException("connection closed before the generation completed");
    }

    /**
     * @param speed default: 1, range: 0.5 ~ 2.0
     * @return wave stream
     */
    public InputStream synthesize(String text, Voice voice, float speed) throws IOException {
        try {
            JsonObject query = new JsonObject();
            query.add("data", createArguments(text, voice, speed));
logger.log(Level.TRACE, query);
            String response = target.path(API).path("call/generate").request()
                    .post(Entity.entity(gson.toJson(query), MediaType.APPLICATION_JSON), String.class);
            String eventId = gson.fromJson(response, JsonObject.class).get("event_id").getAsString();

            // the first output is the "Candidate 1" player
            JsonObject file = waitResult(eventId).get(0).getAsJsonObject().getAsJsonObject("value");
            String path = file.get("path").getAsString();
logger.log(Level.DEBUG, "generated: " + path);
            return new ByteArrayInputStream(target.path(API).path("file=" + path).request().get(byte[].class));
        } catch (ProcessingException | WebApplicationException e) {
            throw new IOException(e);
        }
    }
}
