[![Release](https://jitpack.io/v/umjammer/vavi-speech2.svg)](https://jitpack.io/#umjammer/vavi-speech2)
[![Java CI](https://github.com/umjammer/vavi-speech2/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/vavi-speech2/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/vavi-speech2/actions/workflows/codeql-analysis.yml/badge.svg)](https://github.com/umjammer/vavi-speech2/actions/workflows/codeql-analysis.yml)
![Java](https://img.shields.io/badge/Java-25-b07219)

# vavi-speech2

<img alt="yukkuries" src="https://github.com/umjammer/vavi-speech2/assets/493908/5ccc63da-5dc8-40ac-b6f6-d8dce89b7cf7" width="300" />

Text to Speech and Speech to Text (JSAPI2) engines for Java

| **Type**                    | **Description**                                                                                                                                                                                   | **Sythesizer** | **Recognizer** | **Quality** | **Comment**      |
|:----------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:--------------:|:--------------:|:-----------:|:-----------------|
| AquesTalk10                 | [AquesTalk](https://www.a-quest.com/products/aquestalk.html), JNA                                                                                                                                 |       ✅        |       -        |     😐      | ゆっくり             |
| Google Cloud Text To Speech | [Google Cloud Text To Speech](https://cloud.google.com/text-to-speech/docs/quickstart-client-libraries), Library                                                                                  |       ✅        |       🚧       |     👑      |                  |
| Cocoa                       | [Rococoa](https://github.com/iterate-ch/rococoa/blob/d5fdd3b884d5f044bc0b168aff66e5f52a014da8/rococoa/rococoa-contrib/src/test/java/org/rococoa/contrib/appkit/NSSpeechSynthesizerTest.java), JNA |       ✅        |       🚫       |     😐      |                  |
| Open JTalk                  | [jtalkdll](https://github.com/rosmarinus/jtalkdll), JNA                                                                                                                                           |       ✅        |       -        |     💩      |                  |
| VoiceVox                    | [VOICEVOX](https://voicevox.hiroshiba.jp/), REST                                                                                                                                                  |       ✅        |       -        |     😃      | ずんだもん            |
| CoeiroInk                   | [CoeiroInk](https://coeiroink.com/), REST                                                                                                                                                         |       ✅        |       -        |     😃      | つくよみちゃん          |
| Gyutan (Open JTalk in Java) | [Gyutan](https://github.com/umjammer/Gyutan), Library                                                                                                                                             |       ✅        |       -        |     💩      |                  |
| AivisSpeech                 | [Aivis Project](https://aivis-project.com/), REST                                                                                                                                                 |       ✅        |       -        |     👑      |                  |
| Google AI Studio            | [Google Gemini API](https://ai.google.dev/gemini-api/docs/quickstart?lang=python#java_1), Library                                                                                                 |       ✅        |       -        |     🚀      |
| Qwen3-TTS                   | [Openai API](https://developers.openai.com/api/docs/guides/text-to-speech/), REST                                                                                                                 |       ✅        |       -        |     💡      | voice cloning!   |
| VoiceStudio                 | [VoiceStudio](https://voicestudio.sh/) (Openai API compatible), REST                                                                                                                              |       ✅        |       -        |     💡      | voice cloning!   |
| Irodori-TTS                 | [Irodori-TTS](https://github.com/Aratako/Irodori-TTS) (gradio api), REST                                                                                                                          |       ✅        |       -        |     💡      | voice cloning!   |

## Install

### maven

 * https://jitpack.io/#umjammer/vavi-speech2

### AquesTalk10

 * place `AquesTalk10.framework` into `~/Library/Frameworks`
 * create symbolic link `AquesTalk10.framework/AquesTalk` as `AquesTalk10.framework/AquesTalk10`
 * write `aquesTalk10DevKey` into `local.properties`
 * ⚠️ x86_64 only

### Google Cloud Text To Speech

 * [get token as json](https://cloud.google.com/text-to-speech/docs/quickstart-client-libraries)
 * set system property `"vavi.speech.googlecloud.credential"` `your_json_path`

### Open JTalk

 * make `libjtalk.dylib` from https://github.com/rosmarinus/jtalkdll
 * locate `libjtalk.dylib` into java classpath or `jna.library.path` system property

### VOICEVOX

 * [download](https://voicevox.hiroshiba.jp/) the application
 * run the application before using this library

### COEIROINK

* [download](https://coeiroink.com/) the application
* run the application before using this library

### ~~DoCoMo AI Agent API~~ (end of service)

 * ~~https://agentcraft.sebastien.ai/~~

### AivisSpeech

* [download](https://aivis-project.com/) the application
* run the application before using this library

### Google Gemini API (Google AI Studio)

* [get](https://aistudio.google.com/apikey) api key
* set environment variable `"GOOGLE_API_KEY"` the api key
* 💰️this is not free

### Qwen3-TTS

* install https://github.com/umjammer/Qwen3-TTS-Openai-Fastapi (anything is ok as long as it's openai-compatible api)
* run the server before using this library, don't forget to adjust port no.
* default url is `http://localhost:50090`. this is modifiable by the system property `vavi.speech.qwen3tts.url`

### VoiceStudio

* install VoiceStudio.app and run it before using this library
* default url is `http://127.0.0.1:3900` (the app's backend). this is modifiable by the system property `vavi.speech.voicestudio.url`
* voice profiles created in the app (cloned voices) are listed as voices

### Irodori-TTS

* install https://github.com/Aratako/Irodori-TTS (v5)
* run the server before using this library
  ```shell
  uv run --no-sync python gradio_app.py --server-name 0.0.0.0 --server-port 7860
  ```
* default url is `http://127.0.0.1:7860`. this is modifiable by the system property `vavi.speech.irodoritts.url`
* voices are
  * `reference` ... clones the reference audio
  * `caption` ... a voice described by the voice caption
  * `none` ... a voice the model picks

## Usage

### system property

 * `vavi.speech.voicevox.url` ... the VOICEVOX api server url, default is `http://localhost:50021`.
 * `vavi.speech.coeiroink.url` ... the COEIROINK api server url, default is `http://localhost:50032`.
 * `vavi.speech.aivis.url` ... the AivisSpeech api server url, default is `http://localhost:10101`.
 * `vavi.speech.qwen3tts.url` ... the Qwen3-TTS api server url, default is `http://localhost:50090`.

### system property (qwen3-tts specific)

 * `vavi.speech.qwen3tts.clone` ... use clone voice or not, default is `false`.
 * `vavi.speech.qwen3tts.refAudio` ... when using clone voice, set reference audio file path. (only wav file is tested)
 * `vavi.speech.qwen3tts.refText` ... when using clone voice, set reference text. (transcription of the audio above)
 * `vavi.speech.qwen3tts.language` ... a language for speech, default is `Auto`.

### system property (voice-studio specific)

 * `vavi.speech.voicestudio.url` ... the VoiceStudio api server url, default is `http://127.0.0.1:3900`.
 * `vavi.speech.voicestudio.clone` ... clone voice by the reference audio below or not, default is `false`. (when `false`, the selected voice (profile) is used)
 * `vavi.speech.voicestudio.refAudio` ... when using clone voice, set reference audio file path. (wav, mp3)
 * `vavi.speech.voicestudio.refText` ... when using clone voice, set reference text. (transcription of the audio above)
 * `vavi.speech.voicestudio.language` ... a language for speech (ISO 639-1, e.g. `ja`), default is auto detection.

### system property (irodori-tts specific)

 * `vavi.speech.irodoritts.url` ... the Irodori-TTS gradio server url, default is `http://127.0.0.1:7860`.
 * `vavi.speech.irodoritts.refAudio` ... reference audio file path for the voice `reference`. (wav, mp3, transcription is not needed)
 * `vavi.speech.irodoritts.voiceCaption` ... description of the speaker for the voice `caption`. (e.g. `落ち着いた低い声の男性`)
 * `vavi.speech.irodoritts.styleCaption` ... description of the speaking style, optional.
 * `vavi.speech.irodoritts.seed` ... seed, default is random.

### user

  * [zundamod](https://github.com/umjammer/zundamod)
  * [w/ chatGPT](https://github.com/umjammer/vavi-speech-sandbox/)
  * [RPC](https://github.com/umjammer/vavi-speech-rpc/)

### \[ACP] facial expression timeline

  * voice strings → ACP → facial expression timeline
  * animation by facial expression timeline + lip-sync 
  * [demo](src/test/java/vavi/speech/view/yukkuri/YukkuriDemo.java)

## Reference

 * [jsr113](https://github.com/JVoiceXML/jsapi)
   * [vavi patched](https://github.com/umjammer/jsapi) (volume enabled)
 * https://huggingface.co/datasets/Elite35P-Server/EliteVoiceProject

## TODO

 * ~~speech.properties~~
 * engine
   * ~~https://github.com/Aratako/Irodori-TTS~~ (done)
   * [watson](https://www.ibm.com/watson/jp-ja/developercloud/text-to-speech.html)
   * ~~[open jtalk](http://open-jtalk.sourceforge.net/)~~
     * ~~https://github.com/icn-lab/Gyutan~~ (done)
   * [festival](https://github.com/festvox/festival)
   * amazon polly
   * microsoft cognitive services text to speech
   * ~~https://github.com/julius-speech/julius~~ -> Gyutan
   * ~~VoiceVox~~
     * ~~search レキシカ voice and parameter~~ (wip)
       * vavi.speech.voicevox.VoiceVoxTest#test5
       * RekishikaTest
   * https://github.com/espeak-ng/espeak-ng
   * https://github.com/festvox/flite
 * ~~text analytics + nicotalk character emotion (nicotalk branch)~~
   * ~~wave lipsync~~
     * ~~https://github.com/hecomi/MMD4Mecanim-LipSync-Plugin/blob/master/Assets/LipSync/Core/LipSyncCore.cs~~
 * VoiceVox editor compatible
   * ~~[CoeiroInk](https://coeiroink.com/)~~ ... ~~api doesn't work~~ ~~api is different from VoiceVox?~~ yes
     * ~~https://github.com/sevenc-nanashi/coeiroink-v2-bridge~~
     * ~~https://github.com/sinsen9000/MultiSpeech~~ api is old
   * [LMROID](https://lmroidsoftware.wixsite.com/nhoshio)
   * [SHAREVOX](https://www.sharevox.app)
   * [http://itvoice.starfree.jp/](http://itvoice.starfree.jp/)
 * ~~AVSpeechSynthesizer needs [obj-c block](https://github.com/umjammer/rococoa/discussions/23)~~
 * ~~rcp client/server (wip)~~ -> [vavi-speech-rpc](https://github.com/umjammer/vavi-speech-rpc)
 * ~~\[googlecloud] [setting by system property instead of env](https://github.com/umjammer/vavi-speech2?tab=readme-ov-file)~~
 * integrate qwen3 language (but system props language doesn't work)
 * https://github.com/litagin02/Style-Bert-VITS2

---

<sub>images by <a href="https://commons.nicovideo.jp/works/nc327182">霊夢</a>, <a href="https://commons.nicovideo.jp/works/nc327184">魔理沙</a>, <a href="https://seiga.nicovideo.jp/seiga/im10865385">ずんだもん</a></sub>
