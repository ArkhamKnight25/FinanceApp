package com.example.FinanceApp.service.chat;
import com.example.FinanceApp.exception.UnsupportedChatQueryException;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class ChatOrchestrator {

    private final IntentClassifier intentClassifier;
    private final AiExplanationService aiExplanationService;

    public ChatOrchestrator(IntentClassifier intentClassifier, AiExplanationService aiExplanationService) {
        this.intentClassifier = intentClassifier;
        this.aiExplanationService = aiExplanationService;
    }

    public String handle(String userMessage, HttpSession session) {
        IntentClassifier.Intent intent = intentClassifier.classify(userMessage);

        return switch (intent) {
            case REPORT_MONTHLY ->
                    aiExplanationService.answerSpecificQuestion("How do I see my monthly report?");

            case REPORT_YEARLY ->
                    aiExplanationService.answerSpecificQuestion("How do I see my yearly summary?");

            case GENERAL_HELP, TRANSACTION_HELP, CATEGORY_HELP, GOAL_PROGRESS ->
                    aiExplanationService.answerSpecificQuestion(userMessage);

            case UNSUPPORTED ->
                    throw new UnsupportedChatQueryException();

            default ->
                    throw new UnsupportedChatQueryException();
        };
    }
}