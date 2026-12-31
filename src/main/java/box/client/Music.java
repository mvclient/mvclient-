package box.client;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Toca config/mvclient/musica.wav e acompanha a letra de musica.lrc */
public class Music {
    private static final Pattern LINE = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)](.*)");
    private static final TreeMap<Long, String> LYRICS = new TreeMap<>();
    private static Clip clip;

    public static String toggle(Path dir) {
        if (clip != null) {
            clip.close();
            clip = null;
            return "Música parada";
        }
        try {
            Files.createDirectories(dir);
            Path wav = dir.resolve("musica.wav");
            if (!Files.exists(wav)) return "Coloque musica.wav em " + dir;
            LYRICS.clear();
            Path lrc = dir.resolve("musica.lrc");
            if (Files.exists(lrc)) {
                for (String line : Files.readAllLines(lrc, StandardCharsets.UTF_8)) {
                    Matcher m = LINE.matcher(line.trim());
                    if (m.matches()) {
                        long ms = Long.parseLong(m.group(1)) * 60000
                                + (long) (Double.parseDouble(m.group(2)) * 1000);
                        LYRICS.put(ms, m.group(3).trim());
                    }
                }
            }
            clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(wav.toFile()));
            clip.start();
            return "Tocando";
        } catch (Exception e) {
            clip = null;
            return "Erro na música: " + e.getMessage();
        }
    }

    public static String currentLine() {
        if (clip == null) return "";
        var entry = LYRICS.floorEntry(clip.getMicrosecondPosition() / 1000);
        return entry == null ? "" : entry.getValue();
    }
}
