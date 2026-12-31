package net.microfalx.bootstrap.ai.openai;

import net.microfalx.bootstrap.ai.api.AiNotFoundException;
import net.microfalx.bootstrap.ai.api.Chat;
import net.microfalx.bootstrap.ai.api.Model;
import net.microfalx.bootstrap.ai.api.Prompt;
import net.microfalx.bootstrap.ai.core.AbstractChatFactory;
import net.microfalx.lang.StringUtils;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

public class OpenAiChatFactory extends AbstractChatFactory {

    @Override
    public Chat createChat(Prompt prompt, Model model) {
        if (StringUtils.isEmpty(model.getModelName())) {
            throw new AiNotFoundException("The model name is required for OpenAI");
        }
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(createOptions(model))
                .build();
        return new OpenAiChat(prompt, model).setChatModel(chatModel);
    }

    private OpenAiChatOptions createOptions(Model model) {
        OpenAiChatOptions.Builder builder = OpenAiChatOptions.builder()
                .baseUrl(getProperties().getOpenAiUri())
                .apiKey(getProperties().getOpenAiApiKey())
                .model(model.getModelName())
                .temperature(model.getTemperature())
                .topP(model.getTopP());
        if (model.getMaximumOutputTokens() != null) {
            builder.maxTokens(model.getMaximumOutputTokens());
        }
        return builder.build();
    }
}
