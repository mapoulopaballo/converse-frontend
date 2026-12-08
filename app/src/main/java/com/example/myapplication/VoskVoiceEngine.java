package com.example.myapplication;

import android.content.Context;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;
import org.vosk.android.StorageService;

@SuppressWarnings("SpellCheckingInspection")
public class VoskVoiceEngine implements RecognitionListener {

    private static final String TAG = "VoskVoiceEngine";
    private static final float SAMPLE_RATE = 16000.0F;

    private final Context context;
    private final VoiceWakeWordListener voiceWakeWordListener;

    private boolean isListeningToCommands = false;
    private boolean isListening = false;
    private boolean wakeWordTriggered = false;

    private Model voskModel;
    private Recognizer recognizer;
    private SpeechService speechService;

    public VoskVoiceEngine(Context context , VoiceWakeWordListener voiceWakeWordListener) {
        this.context = context;
        this.voiceWakeWordListener = voiceWakeWordListener;
    }

    public void initialize() {
        StorageService.unpack(context , "model-en" , "vosk_working_model" ,
                model -> {
            voskModel = model;
            if(voiceWakeWordListener != null) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(voiceWakeWordListener::onEngineInitialized);
            }
            },
                exception -> new android.os.Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(context , "Engine Setup Error: " + exception.getMessage() , Toast.LENGTH_LONG).show()));
    }

    public void startListening(boolean isHudActive) {
        if(isListening) {
            return;
        }

        this.isListeningToCommands = isHudActive;
        this.wakeWordTriggered = false;

        if(voskModel != null && speechService == null) {
            try {
               if(recognizer != null) {
                   recognizer.close();
               }

               if(isHudActive) {
                   recognizer = new Recognizer(voskModel , SAMPLE_RATE);
               }

               else {
                    String grammarJson = "[\"hey converse\" , \"hey\" , \"converse\" , \"[unk]\"]";
                    recognizer = new Recognizer(voskModel , SAMPLE_RATE , grammarJson);
               }

                speechService = new SpeechService(recognizer , SAMPLE_RATE);
                speechService.startListening(this);
                isListening = true;

            }catch (Exception e) {
                Log.e(TAG , "Error starting speech service" , e);
            }
        }
    }

    public void stopListening() {
        if(speechService != null) {
            speechService.stop();
            speechService.shutdown();
            speechService = null;
        }

        if(recognizer != null) {
            recognizer.close();
            recognizer = null;
        }

        isListening = false;
        isListeningToCommands = false;
        wakeWordTriggered = false;

    }

    public boolean isModeLoaded() {
        return voskModel != null;
    }

    @Override
    public void onPartialResult(String hypothesis) {
        processSpeech(hypothesis , false);
    }

    @Override
    public void onResult(String hypothesis) {
        processSpeech(hypothesis , true);
    }

    @Override
    public void onFinalResult(String hypothesis) {
        processSpeech(hypothesis , true);
        wakeWordTriggered = false;
    }

    @Override
    public void onError(Exception exception) {
        Log.e(TAG , "Vosk Error: " , exception);
    }

    @Override
    public void onTimeout() {}

    private void processSpeech(String hypothesis , boolean isFinal) {
        if(hypothesis == null) {
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject(hypothesis);
            String textResult = jsonObject.optString("text" , "").toLowerCase().trim();

            if(textResult.isEmpty()) {
                textResult = jsonObject.optString("partial" , "").toLowerCase().trim();
            }

            if(textResult.isEmpty()) {
                return;
            }

            if(isListeningToCommands) {
                Log.d(TAG , "HUD Captured User Speech:" + textResult);

                if(voiceWakeWordListener != null) {
                    final String finalText = textResult;

                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            if(isFinal) {
                                voiceWakeWordListener.onSpeechCaptured(finalText);
                            }
                            else {
                                voiceWakeWordListener.onPartialSpeechCaptured(finalText);
                            }
                    });
                }
            }
            else {
                if(textResult.contains("hey converse")) {
                    if(!wakeWordTriggered) {
                        wakeWordTriggered = true;
                        Log.d(TAG , "Wake Word detected!");
                        if(voiceWakeWordListener != null) {
                            voiceWakeWordListener.onWakeWordDetected();
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("VoskVoiceEngine" , "Error parsing speech hypothesis JSON" , e);
        }
    }
}
















