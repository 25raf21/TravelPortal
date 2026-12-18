package auth;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public final class AudioPlayer {
    private AudioPlayer() {}

    public static void playMp3(String relativePath) {
        File audioFile = Path.of(relativePath).toFile();
        if (!audioFile.exists() || !audioFile.isFile()) {
            System.out.println("Audio file not found: " + audioFile.getAbsolutePath());
            return;
        }

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                System.out.println("Playing audio: " + audioFile.getName());
                Desktop.getDesktop().open(audioFile);
                return;
            }
            System.out.println("Desktop audio launch is not supported on this system.");
        } catch (IOException e) {
            System.out.println("Could not play audio file: " + e.getMessage());
        }
    }
}
