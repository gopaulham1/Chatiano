package com.example.chatabroad;

public interface ChatInterface {
    void sendMessage();
    void sendNotification(final String input);
    void initializeControllers();
    void setTheOnClickListeners();
}
