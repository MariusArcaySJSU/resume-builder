package App.Model.ChatGptService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.errors.OpenAIIoException;
import com.openai.errors.OpenAIServiceException;
import com.openai.errors.RateLimitException;
import com.openai.errors.UnauthorizedException;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import App.AppPaths;
import io.github.cdimascio.dotenv.Dotenv;

public class ChatGptService {

    private static final String API_KEY_NAME = "OPENAI_API_KEY";
    private static final String model = "gpt-4o-mini";
    private static final int maxTokensPerMessage = 8000;

    /** Returns the saved API key, or null if none is set. */
    public static String getApiKey() {
        Dotenv dotenv = Dotenv.configure().directory(AppPaths.ROOT.toString()).ignoreIfMissing().load();
        String apiKey = dotenv.get(API_KEY_NAME);
        return (apiKey == null || apiKey.isBlank()) ? null : apiKey.trim();
    }

    /** Saves the API key to .env, keeping any other entries in the file. */
    public static void saveApiKey(String apiKey) throws IOException {
        Path envFile = AppPaths.resolve(".env");
        List<String> lines = Files.exists(envFile) ? new ArrayList<>(Files.readAllLines(envFile)) : new ArrayList<>();
        lines.removeIf(line -> line.trim().startsWith(API_KEY_NAME + "="));
        lines.add(API_KEY_NAME + "=" + apiKey.trim());
        Files.write(envFile, lines);
    }

    public String sendPrompt(String systemPrompt, String userMessage) throws Exception {

        String apiKey = getApiKey();
        if (apiKey == null) throw new Exception("No OpenAI API key is set. Add one under Edit > Edit API Key.");

        OpenAIClient client = OpenAIOkHttpClient.builder()
            .apiKey(apiKey)
            .build();

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
            .model(model)
            .maxCompletionTokens(maxTokensPerMessage)
            .addSystemMessage(systemPrompt)
            .addUserMessage(userMessage)
            .build();

        try {
            ChatCompletion chatCompletion = client.chat().completions().create(params);

            if (chatCompletion.choices().isEmpty()) throw new Exception("ChatGPT returned no response.");
            ChatCompletion.Choice choice = chatCompletion.choices().get(0);

            if (ChatCompletion.Choice.FinishReason.LENGTH.equals(choice.finishReason())) {
                throw new Exception("ChatGPT's response was cut off before it finished. Try a shorter manifesto or job description.");
            }

            return choice.message().content()
                .orElseThrow(() -> new Exception("ChatGPT returned an empty response."));

        } catch (UnauthorizedException e) {
            throw new Exception("401: API key is missing, invalid, or incorrect!");
        } catch (RateLimitException e) {
            throw new Exception("429: GPT rate limit or quota exceeded! Check your OpenAI plan and billing.");
        } catch (OpenAIServiceException e) {
            throw new Exception(e.statusCode() + ": " + e.getMessage());
        } catch (OpenAIIoException e) {
            throw new Exception("Couldn't reach OpenAI. Check your internet connection.\n" + e.getMessage());
        } finally {
            client.close();
        }
    }
}
