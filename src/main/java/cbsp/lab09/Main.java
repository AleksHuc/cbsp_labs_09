package cbsp.lab09;

import java.io.IOException;
import java.nio.file.Path;
import processing.core.PApplet;

public final class Main {
    static final Path DEMO = Path.of("media", "sound-visualization-demo.wav");
    static final Path CLOSE_TONES = Path.of("media", "close-tones.wav");
    private static final String USAGE = """
            Usage
            --task1 through --task6   Open the sketch with features through that task.
            --check1 through --check6 Run an individual numerical check without audio output.
            --help                    Show this list.
            With no arguments, open the sketch for Task 6.""";

    private Main() { }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            launch(6);
        } else if (args.length == 1 && args[0].equals("--help")) {
            System.out.println(USAGE);
        } else if (args.length == 1 && args[0].matches("--(task|check)[1-6]")) {
            String command = args[0];
            int task = Character.digit(command.charAt(command.length() - 1), 10);
            if (command.startsWith("--check")) {
                TaskChecks.run(task);
            } else {
                launch(task);
            }
        } else {
            throw new IllegalArgumentException(USAGE);
        }
    }

    private static void launch(int task) {
        PApplet.runSketch(new String[]{SoundVisualization.class.getName()}, new SoundVisualization(task));
    }
}
