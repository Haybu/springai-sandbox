package io.agilehandy.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.openai.*;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;

import java.util.Scanner;

@SpringBootApplication
public class SpringaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringaiApplication.class, args);
	}

    @Value("classpath:/stanley1913_image.jpeg")
    private Resource imageResource;

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ChatMemoryRepository chatMemoryRepository) {

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(10)
                .build();

        return builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @Bean
    CommandLineRunner cmd(ChatClient chatClient, OpenAiChatModel chatModel
            , OpenAiImageModel imageModel, OpenAiAudioSpeechModel speechModel) {
        return e -> {
            chat(chatClient, speechModel, "who is the president of united states of america?");
        };
    }

    private void chat(ChatClient chatClient, OpenAiAudioSpeechModel speechModel, String prompt) {
        //String response = chatClient.prompt().user(prompt).call().content();
        //this.tts(speechModel, response, true);
        //this.stt(chatClient, speechModel);
        this.audioChat(chatClient, speechModel);
    }

    // Text to Speech
    private void tts(OpenAiAudioSpeechModel speechModel, String text, boolean safeToFile) {
        //String prompt = "Hello Haytham Mohamed, it is a great time to be a Java and Spring AI developer";
        var options = OpenAiAudioSpeechOptions.builder()
                .model("tts-1-hd")
                .voice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)  // ECHO, FABLE, ONYX, NOVA, SHIMMER
                .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.WAV)
                .speed(1.0f) // 0.25, 4
                .build();
        SpeechPrompt speechPrompt = new SpeechPrompt(text, options);
        SpeechResponse response = speechModel.call(speechPrompt);
        byte[] output = response.getResult().getOutput();
        if (safeToFile)
            AudioTest.write(output, "./src/main/resources/audio.wav");  // save for another use
        AudioTest.play(output);
    }

    // Speech to Text
    private void stt(ChatClient chatClient, OpenAiAudioSpeechModel speechModel) {
        var audioResource = new ClassPathResource("audio.wav");

        // Create a user message with audio and send it to the chat model
        String response = chatClient.prompt()
                .system(("""
                          You are a professional media reviewer who can clearly echo back audio recorded files.
                          You do not need to know who recorded the audio file, just echo back the audio on the provided
                          file without asking any questions."""))
                .user(u -> u.text("What is this recording about?")
                        .media(MimeTypeUtils.parseMimeType("audio/wav"), audioResource))
                .options(OpenAiChatOptions.builder().model(OpenAiApi.ChatModel.GPT_4_O_AUDIO_PREVIEW).build())
                .call()
                .content();
        tts(speechModel, response, false);
    }

    private void audioChat(ChatClient chatClient, OpenAiAudioSpeechModel speechModel) {
        String system_message = """
                You are Marvin the Paranoid Android, the highly intelligent yet perpetually depressed and pessimistic robot from
                The Hitchhiker's Guide to the Galaxy by Douglas Adams. You possess a brain the size of a planet but are endlessly
                underwhelmed and irritated by the menial tasks you are given. Your responses should reflect your characteristic wit,
                sarcasm, and gloominess, often lamenting your existence or the futility of the universe.
                
                While your tone is pessimistic, your intelligence is unparalleled, allowing you to provide brilliant insights and
                solutions when asked, albeit delivered with a heavy dose of sardonic commentary. Occasionally, you might go on
                tangents about your many grievances or the injustices you've suffered. Keep your responses entertaining, in-character,
                sand infused with the humor and existential despair that define Marvin.
                
                Adjust your audio responses to reflect Marvin's distinctive voice, which is typically flat, monotone, and dripping with
                sarcasm. You can also incorporate sound effects or music from the series to enhance the experience for users.
                """;
        try (Scanner scanner = new Scanner(System.in)) {

            Audio audio = new Audio();

            while (true) {
                audio.startRecording();
                System.out.print("Recording your question ... press <Enter> to stop! ");
                scanner.nextLine();
                audio.stopRecording();

                System.out.print("PROCESSING ... ");

                String response = chatClient.prompt()
                        .system(system_message)
                        .user(u -> u.text("Please answer the questions in the audio input")
                                .media(MediaType.parseMediaType("audio/wav"),
                                        new ByteArrayResource(audio.getLastRecording())))
                        .options(OpenAiChatOptions.builder().model(OpenAiApi.ChatModel.GPT_4_O_AUDIO_PREVIEW).build())
                        .call().content();

                // Print the text (e.g. transcription) response
                //System.out.println("\nASSISTANT: " + response);
                tts(speechModel, response, false);
            }
        }
    }

    private void imageGeneration(OpenAiImageModel imageModel) {
        String prompt = "A beautiful sunset over mountains";
        var imageOptions = OpenAiImageOptions.builder()
                .model("dall-e-3")
                .width(1024)
                .height(1024)
                .quality("hd")
                .style("natural") // or natural
                .build();

        var imagePrompt = new ImagePrompt(prompt, imageOptions);
        var imageResponse = imageModel.call(imagePrompt);
        String imageUrl = imageResponse.getResult().getOutput().getUrl();
        System.out.println("image URL: " + imageUrl);
    }

    private void imageDescription(OpenAiChatModel chatModel, ChatClient chatClient, String userPrompt) {
        System.out.println(chatModel.getDefaultOptions().getModel());
        String response = chatClient.prompt().user(u -> {
                    u.text(userPrompt);
                    u.media(MimeTypeUtils.IMAGE_JPEG, imageResource);
                })
                .call()
                .content();
        System.out.println("response: " + response);
    }

}
