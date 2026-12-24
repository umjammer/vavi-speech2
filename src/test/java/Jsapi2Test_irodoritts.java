/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.logging.Level;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.speech.Engine;
import javax.speech.EngineManager;
import javax.speech.synthesis.Synthesizer;
import javax.speech.synthesis.SynthesizerMode;
import javax.speech.synthesis.Voice;

import vavi.speech.irodoritts.IrodoriTts;
import vavi.speech.irodoritts.jsapi2.IrodoriTtsSynthesizer;
import vavi.speech.irodoritts.jsapi2.IrodoriTtsSynthesizerMode;
import vavi.util.Debug;
import vavi.util.properties.annotation.Property;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;


/**
 * Jsapi2Test_irodoritts. (jsapi2, Irodori-TTS)
 * <p>
 * run the server before testing
 * <pre>
 * uv run --no-sync python gradio_app.py --server-name 0.0.0.0 --server-port 7860
 * </pre>
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 * @version 0.00 2026/12/24 umjammer initial version <br>
 */
@EnabledIf("localServerExists")
@PropsEntity(url = "file:local.properties")
class Jsapi2Test_irodoritts {

    static boolean localPropertiesExists() {
        return Files.exists(Path.of("local.properties"));
    }

    static boolean localServerExists() {
        try (IrodoriTts ignored = new IrodoriTts()) {
            return true;
        } catch (Exception e) {
Debug.println(Level.WARNING, e.getMessage());
            return false;
        }
    }

    @Property(name = "irodoritts.refAudio")
    String refAudio;

    @Property(name = "irodoritts.txt")
    String text = "両者の間には単なる相関関係だけでなく、明確な因果関係が認められます";

    @Property(name = "irodoritts.voice")
    String voiceName = "reference";

    @Property(name = "irodoritts.volume")
    int volume = 10;

    @Property(name = "irodoritts.speed")
    int speed = 100;

    @BeforeEach
    void setUp() throws Exception {
        if (localPropertiesExists()) {
            PropsEntity.Util.bind(this);
        }

        System.setProperty("vavi.speech.irodoritts.refAudio", refAudio);
Debug.print("vavi.speech.irodoritts.refAudio: " + refAudio);
    }

    @Test
    void test01() throws Exception {
        assumeTrue(!voiceName.equals("reference") || Files.exists(Path.of(refAudio)), "no reference audio");
        speak(text);
    }

    /** checks wave data and speed */
    @Test
    void test02() throws Exception {
        assumeTrue(Files.exists(Path.of(refAudio)), "no reference audio");
        System.setProperty("vavi.speech.irodoritts.seed", "1");
        try (IrodoriTts irodoriTts = new IrodoriTts()) {
            assertEquals(IrodoriTts.Voice.REFERENCE, irodoriTts.getDefaultVoice());
            double normal = seconds(irodoriTts.synthesize("こんにちは、今日はいい天気ですね。", IrodoriTts.Voice.REFERENCE, 1));
            double fast = seconds(irodoriTts.synthesize("こんにちは、今日はいい天気ですね。", IrodoriTts.Voice.REFERENCE, 1.6f));
Debug.print("normal: " + normal + " s, fast: " + fast + " s");
            assertTrue(normal > 0.5);
            assertTrue(fast < normal);
        } finally {
            System.clearProperty("vavi.speech.irodoritts.seed");
        }
    }

    /** */
    static double seconds(InputStream wave) throws Exception {
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(wave))) {
            assertEquals(48000, ais.getFormat().getSampleRate());
            return ais.getFrameLength() / ais.getFormat().getFrameRate();
        }
    }

    /** */
    void speak(String text) throws Exception {
        Synthesizer synthesizer = (Synthesizer) EngineManager.createEngine(new IrodoriTtsSynthesizerMode());
        assertInstanceOf(IrodoriTtsSynthesizer.class, synthesizer);

        synthesizer.addSynthesizerListener(System.err::println);
        synthesizer.allocate();
        synthesizer.waitEngineState(Engine.ALLOCATED);
        synthesizer.resume();
        synthesizer.waitEngineState(Synthesizer.RESUMED);

        Voice voice = Arrays.stream(((SynthesizerMode) synthesizer.getEngineMode()).getVoices()).filter(v -> v.getName().equals(voiceName)).findFirst().get();
        synthesizer.getSynthesizerProperties().setVoice(voice);
        synthesizer.getSynthesizerProperties().setVolume(volume);
        synthesizer.getSynthesizerProperties().setSpeakingRate(speed); // 50 ~ 100 ~ 200 TODO not spec

        for (String line : text.split("。")) {
            System.out.println(line);
            synthesizer.speak(line, System.err::println);
        }

        synthesizer.waitEngineState(Synthesizer.QUEUE_EMPTY);
        synthesizer.deallocate();
    }
}
