package com.example.myapplication;

public interface VoiceWakeWordListener {
    void onWakeWordDetected();
    void onEngineInitialized();
    void onSpeechCaptured(String text);
    void onPartialSpeechCaptured(String text);
}
