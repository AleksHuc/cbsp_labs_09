package cbsp.lab09;

import com.jsyn.data.FloatSample;
import com.jsyn.util.SampleLoader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import processing.sound.FFT;

final class TaskChecks {
    private static final int SAMPLE_RATE = 48_000;
    private static final int WINDOW_LENGTH = 2048;

    private TaskChecks() { }

    static void run(int task) throws IOException {
        switch (task) {
            case 1 -> checkTimeline();
            case 2 -> checkSeek();
            case 3 -> checkWaveform();
            case 4 -> checkSpectrum();
            case 5 -> checkHistory();
            case 6 -> checkWindows();
            default -> throw new IllegalArgumentException("Unknown task " + task);
        }
        System.out.printf("Task %d passed.%n", task);
    }

    private static void checkTimeline() {
        near("start of track", 100, Timeline.positionX(0, 5, 100, 700), 0);
        near("midpoint of track", 400, Timeline.positionX(2.5f, 5, 100, 700), 0);
        near("end of track", 700, Timeline.positionX(5, 5, 100, 700), 0);
        near("position after the end", 700, Timeline.positionX(6, 5, 100, 700), 0);
    }

    private static void checkSeek() {
        near("time at x = 250", 1.25, Timeline.timeAtX(250, 100, 700, 5), 0);
        near("time at x = 400", 2.5, Timeline.timeAtX(400, 100, 700, 5), 0);
        near("click before start", 0, Timeline.timeAtX(95, 100, 700, 5), 0);
        near("click beyond end", 5, Timeline.timeAtX(705, 100, 700, 5), 0);
        near("last seekable sample", 239_999, Timeline.seekFrame(5, SAMPLE_RATE, 240_000), 0);
    }

    private static void checkWaveform() throws IOException {
        near("RMS of a subrange", 0.5, SignalAnalysis.rms(new float[]{1, -0.5f, 0.5f, 1}, 1, 3), 0);
        near("positive sample", 80, SignalAnalysis.waveformY(0.5f, 100, 40), 0);
        near("negative sample", 120, SignalAnalysis.waveformY(-0.5f, 100, 40), 0);

        float[] samples = readMono(Main.DEMO, 240_000);
        float silence = SignalAnalysis.rms(samples, 0, WINDOW_LENGTH);
        float quiet = SignalAnalysis.rms(samples, 48_000, 48_000 + WINDOW_LENGTH);
        float loud = SignalAnalysis.rms(samples, 76_800, 76_800 + WINDOW_LENGTH);
        near("silence RMS", 0, silence, 0.00001);
        near("quiet tone RMS", 0.177, quiet, 0.001);
        near("loud tone RMS", 0.460, loud, 0.001);
        System.out.printf(Locale.ROOT, "RMS  silence %.3f, quiet %.3f, loud %.3f%n", silence, quiet, loud);
    }

    private static void checkSpectrum() throws IOException {
        near("FFT bin spacing", 23.4375, SignalAnalysis.binFrequency(1, SAMPLE_RATE, WINDOW_LENGTH), 0);
        near("quiet bar", 25, SignalAnalysis.magnitudeHeight(0.2f, 100), 0.0001);
        near("loud bar", 75, SignalAnalysis.magnitudeHeight(0.6f, 100), 0.0001);
        near("zero bar", 0, SignalAnalysis.magnitudeHeight(0, 100), 0);

        float[] samples = readMono(Main.DEMO, 240_000);
        float[] quiet = FFT.analyzeSample(Arrays.copyOfRange(samples, 48_000, 48_000 + WINDOW_LENGTH),
                WINDOW_LENGTH / 2);
        float[] loud = FFT.analyzeSample(Arrays.copyOfRange(samples, 76_800, 76_800 + WINDOW_LENGTH),
                WINDOW_LENGTH / 2);
        int quietPeak = largestBin(quiet);
        int loudPeak = largestBin(loud);
        float frequency = SignalAnalysis.binFrequency(quietPeak, SAMPLE_RATE, WINDOW_LENGTH);
        near("quiet tone frequency", 937.5, frequency, 0);
        near("loud peak bin", quietPeak, loudPeak, 0);
        require(loud[loudPeak] > 2 * quiet[quietPeak], "The loud tone should have a higher peak.");
        System.out.printf(Locale.ROOT, "Peak at %.1f Hz for both sections.%n", frequency);
    }

    private static void checkHistory() throws IOException {
        float[] levels = SignalAnalysis.history(readMono(Main.DEMO, 240_000), SAMPLE_RATE);
        near("number of history intervals", 50, levels.length, 0);
        near("first silent interval", 0, levels[0], 0.00001);
        near("quiet interval", 0.177, levels[10], 0.001);
        near("loud interval", 0.460, levels[16], 0.001);
        near("frame just before 100 ms", 0, SignalAnalysis.historyIndex(4799, SAMPLE_RATE, levels.length), 0);
        near("frame at 100 ms", 1, SignalAnalysis.historyIndex(4800, SAMPLE_RATE, levels.length), 0);
        near("seek to 2.5 seconds", 25, SignalAnalysis.historyIndex(120_000, SAMPLE_RATE, levels.length), 0);
        near("recording end", 49, SignalAnalysis.historyIndex(240_000, SAMPLE_RATE, levels.length), 0);

        float[] partial = new float[4801];
        partial[4800] = 0.5f;
        float[] partialLevels = SignalAnalysis.history(partial, SAMPLE_RATE);
        near("number of intervals with a partial tail", 2, partialLevels.length, 0);
        near("last partial interval RMS", 0.5, partialLevels[1], 0);
        System.out.printf("%d intervals of 100 ms.%n", levels.length);
    }

    private static void checkWindows() throws IOException {
        float[] samples = readMono(Main.CLOSE_TONES, 96_000);
        int center = samples.length / 2;
        float[] shortSpectrum = SignalAnalysis.windowSpectrum(samples, center, 512);
        float[] longSpectrum = SignalAnalysis.windowSpectrum(samples, center, 4096);
        near("short spectrum length", 256, shortSpectrum.length, 0);
        near("long spectrum length", 2048, longSpectrum.length, 0);
        near("short window local maxima in the comparison range", 1, peakCount(shortSpectrum, 512), 0);
        near("long window local maxima in the comparison range", 2, peakCount(longSpectrum, 4096), 0);
        near("first long-window peak magnitude", 0.3, longSpectrum[80], 0.002);
        near("second long-window peak magnitude", 0.3, longSpectrum[84], 0.002);
        require(longSpectrum[82] < 0.5 * longSpectrum[80], "The long window should reveal a dip between the tones.");
        System.out.println("512 samples show one peak. 4096 samples resolve 937.5 Hz and 984.375 Hz.");
    }

    private static int peakCount(float[] spectrum, int windowLength) {
        int count = 0;
        for (int bin = 1; bin < spectrum.length - 1; bin++) {
            double frequency = bin * (double) SAMPLE_RATE / windowLength;
            if (frequency >= 700 && frequency <= 1200 && spectrum[bin] > 0.05f
                    && spectrum[bin] > spectrum[bin - 1] && spectrum[bin] > spectrum[bin + 1]) {
                count++;
            }
        }
        return count;
    }

    private static int largestBin(float[] magnitudes) {
        int peak = 0;
        for (int i = 1; i < magnitudes.length; i++) {
            if (magnitudes[i] > magnitudes[peak]) {
                peak = i;
            }
        }
        return peak;
    }

    private static float[] readMono(Path path, int expectedFrames) throws IOException {
        FloatSample wav = SampleLoader.loadFloatSample(path.toFile());
        require(wav.getChannelsPerFrame() == 1 && wav.getFrameRate() == SAMPLE_RATE
                && wav.getNumFrames() == expectedFrames, "Unexpected WAV format or length in " + path);
        float[] samples = new float[expectedFrames];
        wav.read(samples);
        return samples;
    }

    private static void near(String label, double expected, double actual, double tolerance) {
        require(Math.abs(actual - expected) <= tolerance,
                label + " expected " + expected + ", got " + actual);
    }

    private static void require(boolean passed, String message) {
        if (!passed) {
            throw new IllegalStateException(message);
        }
    }
}
