/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.speech.irodoritts.jsapi2;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.speech.SpeechLocale;
import javax.speech.synthesis.Voice;

import vavi.speech.WrappedVoice;
import vavi.speech.irodoritts.IrodoriTts;

import static java.lang.System.getLogger;


/**
 * IrodoriTtsVoice.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-24 nsano initial version <br>
 */
public class IrodoriTtsVoice extends WrappedVoice<IrodoriTts.Voice> {

    private static final Logger logger = getLogger(IrodoriTtsVoice.class.getName());

    /** */
    public static final IrodoriTtsVoice factory = new IrodoriTtsVoice();

    /** for factory use only */
    private IrodoriTtsVoice() {
        super(null);
    }

    /** */
    protected IrodoriTtsVoice(IrodoriTts.Voice nativeVoice) {
        super(new SpeechLocale(Locale.JAPANESE.toLanguageTag()),
                nativeVoice.getName(),
                Voice.GENDER_DONT_CARE,
                Voice.AGE_DONT_CARE,
                Voice.VARIANT_DONT_CARE,
                nativeVoice);
    }

    @Override
    public List<IrodoriTts.Voice> getAllNativeVoices() {
        return nativeVoices;
    }

    @Override
    public List<WrappedVoice<IrodoriTts.Voice>> getAllVoices() {
        List<WrappedVoice<IrodoriTts.Voice>> voices = new ArrayList<>();
        nativeVoices.stream().map(IrodoriTtsVoice::new).forEach(voices::add);
        return voices;
    }

    /** empty when the server is not running */
    private static final List<IrodoriTts.Voice> nativeVoices = new ArrayList<>();

    static {
        try (IrodoriTts ignored = new IrodoriTts()) { // connection check
            nativeVoices.addAll(Arrays.asList(IrodoriTts.Voice.values()));
        } catch (Throwable e) {
            logger.log(Level.INFO, "no Irodori-TTS server found");
            logger.log(Level.TRACE, e.getMessage(), e);
        }
    }

    @Override
    public String getDomain() {
        return "general";
    }

    @Override
    public Locale getLocale() {
        return Locale.ROOT;
    }
}
