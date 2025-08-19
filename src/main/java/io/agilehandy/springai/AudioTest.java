package io.agilehandy.springai;

import javax.sound.sampled.*;
import java.io.*;

public class AudioTest {

    public static void play(byte[] decodedBytes) {
        InputStream is = new ByteArrayInputStream(decodedBytes);
        try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(is)) {
            AudioFormat baseFormat = audioIn.getFormat();
            AudioFormat decodedFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.getSampleRate(),
                    16,
                    baseFormat.getChannels(),
                    baseFormat.getChannels() * 2,
                    baseFormat.getSampleRate(),
                    false
            );
            // Convert to PCM if needed so we can reliably stream it.
            AudioInputStream pcmStream = AudioSystem.isConversionSupported(decodedFormat, baseFormat)
                    ? AudioSystem.getAudioInputStream(decodedFormat, audioIn)
                    : audioIn;

            DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcmStream.getFormat());
            try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                line.open(pcmStream.getFormat());
                line.start();

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = pcmStream.read(buffer, 0, buffer.length)) != -1) {
                    if (bytesRead > 0) {
                        line.write(buffer, 0, bytesRead);
                    }
                }

                line.drain();
                line.stop();
            }
        } catch (UnsupportedAudioFileException e) {
            System.err.println("Unsupported audio format. Ensure you are using WAV/PCM: " + e.getMessage());
        } catch (LineUnavailableException e) {
            System.err.println("Audio line unavailable: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error playing audio: " + e.getMessage());
        }
    }

    public static void play(String audioFilePath) {
        File audioFile = new File(audioFilePath);
        if (!audioFile.exists()) {
            System.err.println("Audio file not found: " + audioFile.getAbsolutePath());
            return;
        }

        try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(audioFile)) {
            AudioFormat baseFormat = audioIn.getFormat();
            AudioFormat decodedFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.getSampleRate(),
                    16,
                    baseFormat.getChannels(),
                    baseFormat.getChannels() * 2,
                    baseFormat.getSampleRate(),
                    false
            );
            // Convert to PCM if needed so we can reliably stream it.
            AudioInputStream pcmStream = AudioSystem.isConversionSupported(decodedFormat, baseFormat)
                    ? AudioSystem.getAudioInputStream(decodedFormat, audioIn)
                    : audioIn;

            DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcmStream.getFormat());
            try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                line.open(pcmStream.getFormat());
                line.start();

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = pcmStream.read(buffer, 0, buffer.length)) != -1) {
                    if (bytesRead > 0) {
                        line.write(buffer, 0, bytesRead);
                    }
                }

                line.drain();
                line.stop();
            }
        } catch (UnsupportedAudioFileException e) {
            System.err.println("Unsupported audio format. Ensure you are using WAV/PCM: " + e.getMessage());
        } catch (LineUnavailableException e) {
            System.err.println("Audio line unavailable: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error playing audio: " + e.getMessage());
        }
    }

    public static void write(byte[] data, String filePath) {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(data); // Write the entire byte array to the file
            System.out.println("Bytes successfully written to " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing bytes to file: " + e.getMessage());
        }
    }
}