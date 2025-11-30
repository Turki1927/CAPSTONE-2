package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIContainerAdviceService {

    private final OpenAiChatModel openAiChatModel;

    public String getContainerAdvice(String containerSize, String projectType) {

        String promptText =
                "You are an expert in construction-site logistics and container rental management.\n" +
                        "Your task: provide professional advice about using an official company's containers.\n\n" +

                        "Project type: " + projectType + "\n" +
                        "Requested container size: " + containerSize + "\n\n" +

                        "Your advice must follow these LIMITATIONS:\n" +
                        "- Only discuss container benefits, usage, safety, licensing, maintenance, and efficiency.\n" +
                        "- ONLY speak inside the scope of this system: Users, Containers, Drivers, Companies, Orders, Maintenance.\n" +
                        "- Do NOT generate code or technical setup.\n" +
                        "- Keep the answer clear, practical, and useful.\n\n" +

                        "Provide:\n" +
                        "1. Why using an OFFICIAL company container is better\n" +
                        "2. Safety and compliance benefits\n" +
                        "3. Why the chosen size (" + containerSize + ") may fit the project\n" +
                        "4. One short cost-saving tip";

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .build();

        Prompt prompt = new Prompt(promptText, options);
        ChatResponse response = openAiChatModel.call(prompt);

        return response.getResult().getOutput().getText();
    }
}
