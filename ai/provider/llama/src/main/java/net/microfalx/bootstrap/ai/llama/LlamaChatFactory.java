package net.microfalx.bootstrap.ai.llama;

import net.microfalx.bootstrap.ai.api.AiNotFoundException;
import net.microfalx.bootstrap.ai.api.Chat;
import net.microfalx.bootstrap.ai.api.Model;
import net.microfalx.bootstrap.ai.api.Prompt;
import net.microfalx.bootstrap.ai.core.AbstractChatFactory;
import net.microfalx.lang.StringUtils;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

public class LlamaChatFactory extends AbstractChatFactory {

    @Override
    public Chat createChat(Prompt prompt, Model model) {
        if (StringUtils.isEmpty(model.getModelName())) {
            throw new AiNotFoundException("The model name is required for OpenAI");
        }
        LlamaChat chat = new LlamaChat(prompt, model);
        LlamaServer server = LlamaServerFactory.getInstance().startAsync(chat);
        chat.setServer(server);
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(createOptions(model, server))
                .build();
        chat.setChatModel(chatModel);
        return chat;
    }

    private OpenAiChatOptions createOptions(Model model, LlamaServer server) {
        OpenAiChatOptions.Builder builder = OpenAiChatOptions.builder()
                .baseUrl(server.getUri().toASCIIString())
                .apiKey("dummy")
                .model(model.getModelName())
                .temperature(model.getTemperature())
                .topP(model.getTopP());
        if (model.getMaximumOutputTokens() != null) {
            builder.maxTokens(model.getMaximumOutputTokens());
        }
        return builder.build();
    }
}
