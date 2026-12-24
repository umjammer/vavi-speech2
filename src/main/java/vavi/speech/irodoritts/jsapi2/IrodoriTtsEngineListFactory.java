/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.speech.irodoritts.jsapi2;

import java.util.List;
import javax.speech.EngineList;
import javax.speech.EngineMode;
import javax.speech.spi.EngineListFactory;
import javax.speech.synthesis.SynthesizerMode;
import javax.speech.synthesis.Voice;

import vavi.speech.BaseEnginFactory;
import vavi.speech.WrappedVoice;
import vavi.speech.irodoritts.IrodoriTts;


/**
 * Factory for the IrodoriTts engine.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 * @version 0.00 2026/12/24 umjammer initial version <br>
 */
public class IrodoriTtsEngineListFactory extends BaseEnginFactory<IrodoriTts.Voice> implements EngineListFactory {

    @Override
    public EngineList createEngineList(EngineMode require) {
        return createEngineListForSynthesizer(require);
    }

    @Override
    protected List<WrappedVoice<IrodoriTts.Voice>> geAlltVoices() {
        return IrodoriTtsVoice.factory.getAllVoices();
    }

    @Override
    protected SynthesizerMode createSynthesizerMode(DomainLocale<IrodoriTts.Voice> domainLocale, List<WrappedVoice<IrodoriTts.Voice>> wrappedVoices) {
        return new IrodoriTtsSynthesizerMode("IrodoriTts",
                "IrodoriTts/" + domainLocale.getDomain() + "/" + domainLocale.getLocale(),
                false,
                false,
                false,
                wrappedVoices.toArray(Voice[]::new));
    }
}
