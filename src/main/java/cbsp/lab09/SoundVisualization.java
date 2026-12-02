package cbsp.lab09;

import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Locale;
import javax.swing.SwingUtilities;
import processing.core.PApplet;
import processing.sound.FFT;
import processing.sound.Sound;
import processing.sound.SoundFile;
import processing.sound.Waveform;

public final class SoundVisualization extends PApplet {
    private static final int SAMPLE_RATE = 48_000;
    private static final int WINDOW_WIDTH = 1040;
    private static final int MARGIN = 28;
    private static final int CONTENT_RIGHT = WINDOW_WIDTH - MARGIN;
    private static final int TRACK_LEFT = MARGIN + 28;
    private static final int TRACK_RIGHT = CONTENT_RIGHT - 28;
    private static final int TRACK_Y = 122;
    private static final int HISTORY_COLUMNS = 10;
    private static final int INK = 0xff172732;
    private static final int MUTED = 0xff52636e;
    private static final int GRID = 0xffdce4e7;
    private static final int ACCENT = 0xff007e71;
    private static final int BLUE = 0xff255d9c;

    private final int task;
    private SoundFile sound;
    private float playhead;
    private boolean playing;
    private Waveform waveform;
    private FFT fft;
    private float[] spectrum;
    private float[] levels;
    private float[] shortSpectrum;
    private float[] longSpectrum;
    private boolean comparing;

    SoundVisualization(int task) {
        this.task = task;
    }

    @Override
    public void settings() {
        int windowHeight = task < 3 ? 174 : task < 5 ? 420 : 672;
        size(WINDOW_WIDTH, windowHeight, JAVA2D);
    }

    @Override
    protected void showSurface() {
        Component canvas = (Component) surface.getNative();
        Container content = canvas.getParent();
        Window window = SwingUtilities.getWindowAncestor(canvas);
        // Some window managers add decorations after Processing sets the initial frame size.
        content.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                boolean clipped = content.getWidth() < canvas.getWidth() || content.getHeight() < canvas.getHeight();
                if (canvas.isShowing() && clipped) {
                    Insets insets = window.getInsets();
                    window.setSize(canvas.getWidth() + insets.left + insets.right,
                            canvas.getHeight() + insets.top + insets.bottom);
                }
            }
        });
        super.showSurface();
    }

    @Override
    public void setup() {
        surface.setTitle("CBSP Lab 09 – Sound Visualization");
        textFont(createFont("SansSerif", 14));
        frameRate(60);

        new Sound(this);
        Sound.sampleRate(SAMPLE_RATE);
        sound = new SoundFile(this, Main.DEMO.toAbsolutePath().toString());
        if (task >= 3) {
            // TODO (Task 3): create a Waveform analyzer and connect it to the player.
            throw new UnsupportedOperationException("TODO (Task 3): create a Waveform analyzer and connect it to the player.");
        }
        if (task >= 4) {
            // TODO (Task 4): allocate the spectrum array, then create and connect the FFT analyzer.
            throw new UnsupportedOperationException("TODO (Task 4): allocate the spectrum array, then create and connect the FFT analyzer.");
        }
        if (task >= 5) {
            float[] samples = new float[sound.frames()];
            sound.read(samples);
            levels = SignalAnalysis.history(samples, sound.sampleRate());
        }
        if (task >= 6) {
            SoundFile closeTones = new SoundFile(this, Main.CLOSE_TONES.toAbsolutePath().toString());
            float[] samples = new float[closeTones.frames()];
            closeTones.read(samples);
            int center = samples.length / 2;
            shortSpectrum = SignalAnalysis.windowSpectrum(samples, center, SignalAnalysis.SHORT_WINDOW);
            longSpectrum = SignalAnalysis.windowSpectrum(samples, center, SignalAnalysis.LONG_WINDOW);
        }
        if (task == 1) {
            sound.play();
            playing = true;
        }
    }

    @Override
    public void draw() {
        updatePlayhead();
        background(0xfff0f3f5);
        if (comparing) {
            drawComparison();
            return;
        }

        label("Sound visualization", MARGIN, 39, 24, INK);
        if (task >= 2) {
            String controls = "Space  Play / Pause     ·     Click timeline  Seek";
            if (task >= 6) {
                controls += "     ·     F  Compare FFT windows";
            }
            rightLabel(controls, CONTENT_RIGHT, 38, 13, MUTED);
        }

        drawTimeline();
        if (waveform != null) {
            // TODO (Task 3): fill waveform.data with the recent audio samples.
            float[] samples = waveform.data;
            restoreCenteredMonoLevel(samples);
            drawLevel(samples);
            drawWaveform(samples);
        }
        if (fft != null && spectrum != null) {
            // TODO (Task 4): fill spectrum with the latest FFT bin magnitudes.
            restoreCenteredMonoLevel(spectrum);
            drawLiveSpectrum();
        }
        if (task >= 5) {
            drawHistory();
        }
    }

    @Override
    public void keyReleased() {
        if (task >= 6 && (key == 'f' || key == 'F')) {
            comparing = !comparing;
            return;
        }

        // TODO (Task 2): handle Space in the playback view.
    }

    @Override
    public void mousePressed() {
        // TODO (Task 2): handle a left click on or near the timeline.
    }

    private void updatePlayhead() {
        // Refresh the displayed time from the player and keep the playhead at the end after playback finishes.
        if (playing && sound.isPlaying()) {
            playhead = sound.position();
        } else if (playing) {
            playing = false;
            playhead = sound.duration();
        }
    }

    private static void restoreCenteredMonoLevel(float[] analysis) {
        // Processing Sound 2.4.0 analyzes one output channel, and centered mono sends half to each.
        for (int i = 0; i < analysis.length; i++) {
            analysis[i] *= 2;
        }
    }

    private void togglePlayback() {
        // TODO (Task 2): pause, resume, or restart after the end of the recording.
        throw new UnsupportedOperationException("TODO (Task 2): pause, resume, or restart after the end of the recording.");
    }

    private void seek(float cursorX) {
        // TODO (Task 2): seek to the selected time and preserve the playback state.
        throw new UnsupportedOperationException("TODO (Task 2): seek to the selected time and preserve the playback state.");
    }

    private void drawTimeline() {
        panel(MARGIN, 59, CONTENT_RIGHT - MARGIN, 96);
        String state = playing ? "Playing" : playhead >= sound.duration() ? "Ended" : "Paused";
        label(state, TRACK_LEFT, 94, 15, INK);
        String time = String.format(Locale.ROOT, "%.2f / %.2f s", playhead, sound.duration());
        rightLabel(time, TRACK_RIGHT, 94, 15, INK);
        float x = Timeline.positionX(playhead, sound.duration(), TRACK_LEFT, TRACK_RIGHT);
        strokeWeight(3);
        stroke(GRID);
        // TODO (Task 1): draw the full timeline track.
        stroke(ACCENT);
        // TODO (Task 1): draw the portion of the track up to the playhead.
        strokeWeight(1);
        noStroke();
        fill(ACCENT);
        // TODO (Task 1): draw the circular playhead at the current position.
    }

    private void drawLevel(float[] samples) {
        panel(MARGIN, 171, 152, 229);
        label("Signal level", 45, 202, 17, INK);
        float rms = SignalAnalysis.rms(samples, 0, samples.length);
        label(String.format(Locale.ROOT, "RMS %.3f", rms), 45, 228, 15, MUTED);
        noStroke();
        fill(ACCENT);
        // TODO (Task 3): draw a circle whose diameter follows RMS.
    }

    private void drawWaveform(float[] samples) {
        int left = 196;
        int cardWidth = task >= 4 ? 400 : CONTENT_RIGHT - left;
        panel(left, 171, cardWidth, 229);
        label("Waveform", left + 17, 202, 17, INK);
        Plot plot = new Plot(left + 38, 222, cardWidth - 57, 134);
        float zeroY = plot.bottom() - plot.height() / 2;
        guide(plot, plot.y(), "+1");
        guide(plot, zeroY, "0");
        guide(plot, plot.bottom(), "−1");
        float millis = 1000f * samples.length / Sound.sampleRate();
        label("0", plot.x(), plot.bottom() + 18, 12, MUTED);
        rightLabel(String.format(Locale.ROOT, "%.1f ms", millis), plot.right(), plot.bottom() + 18, 12, MUTED);
        noFill();
        stroke(BLUE);
        // TODO (Task 3): draw a connected waveform from the samples in time order.
    }

    private void drawLiveSpectrum() {
        int left = 612;
        panel(left, 171, CONTENT_RIGHT - left, 229);
        label("Spectrum", left + 17, 202, 17, INK);
        Plot plot = new Plot(left + 38, 222, CONTENT_RIGHT - left - 56, 134);
        spectrumGuides(plot);
        int maxHz = 2500;
        int engineSampleRate = Sound.sampleRate();
        for (int hz = 0; hz <= maxHz; hz += 500) {
            frequencyTick(plot, 0, maxHz, hz);
        }
        noStroke();
        fill(BLUE);
        // TODO (Task 4): draw a bar for each FFT bin in the displayed frequency range.
    }

    private void drawHistory() {
        panel(MARGIN, 416, CONTENT_RIGHT - MARGIN, 232);
        label("Level history · 100 ms per circle", 45, 447, 17, INK);
        if (levels.length == 0) {
            return;
        }

        int frame = Math.round(playhead * sound.sampleRate());
        int selected = SignalAnalysis.historyIndex(frame, sound.sampleRate(), levels.length);
        float gridLeft = 132;
        float firstRowY = 475;
        float columnWidth = (CONTENT_RIGHT - MARGIN - 110f) / HISTORY_COLUMNS;
        float rowHeight = 34;
        for (int first = 0; first < levels.length; first += HISTORY_COLUMNS) {
            int row = first / HISTORY_COLUMNS;
            label(row + " s", 55, firstRowY + row * rowHeight + 4, 12, MUTED);
        }

        // TODO (Task 5): lay out the RMS circles and ring the selected interval.
    }

    private void drawComparison() {
        label("FFT window comparison", MARGIN, 39, 24, INK);
        rightLabel("F  Back to playback", CONTENT_RIGHT, 38, 13, MUTED);
        label("Close tones · 937.5 Hz and 984.4 Hz · same center at 1.00 s", MARGIN, 76, 15, MUTED);
        drawWindowSpectrum(MARGIN, "512 samples · 10.7 ms", shortSpectrum, SignalAnalysis.SHORT_WINDOW);
        drawWindowSpectrum(528, "4096 samples · 85.3 ms", longSpectrum, SignalAnalysis.LONG_WINDOW);
    }

    private void drawWindowSpectrum(int left, String title, float[] magnitudes, int windowLength) {
        panel(left, 101, 484, 420);
        label(title, left + 19, 138, 19, INK);
        Plot plot = new Plot(left + 45, 164, 413, 303);
        int minHz = 700;
        int maxHz = 1200;
        spectrumGuides(plot);
        for (int hz = minHz; hz <= maxHz; hz += 100) {
            frequencyTick(plot, minHz, maxHz, hz);
        }
        noFill();
        stroke(BLUE);
        strokeWeight(2);
        beginShape();
        for (int bin = 0; bin < magnitudes.length; bin++) {
            float hz = SignalAnalysis.binFrequency(bin, SAMPLE_RATE, windowLength);
            if (hz >= minHz && hz <= maxHz) {
                float y = plot.bottom() - SignalAnalysis.magnitudeHeight(magnitudes[bin], plot.height());
                vertex(plot.frequencyX(hz, minHz, maxHz), y);
            }
        }
        endShape();
        strokeWeight(1);
    }

    private void spectrumGuides(Plot plot) {
        guide(plot, plot.y(), "0.8");
        guide(plot, plot.y() + plot.height() / 2, "0.4");
        guide(plot, plot.bottom(), "0");
    }

    private void guide(Plot plot, float y, String caption) {
        stroke(GRID);
        line(plot.x(), y, plot.right(), y);
        rightLabel(caption, plot.x() - 7, y + 4, 12, MUTED);
    }

    private void frequencyTick(Plot plot, int minHz, int maxHz, int hz) {
        textAlign(CENTER, BASELINE);
        label(hz == maxHz ? hz + " Hz" : Integer.toString(hz),
                plot.frequencyX(hz, minHz, maxHz), plot.bottom() + 18, 12, MUTED);
        textAlign(LEFT, BASELINE);
    }

    private void panel(float x, float y, float w, float h) {
        noStroke();
        fill(255);
        rect(x, y, w, h, 9);
    }

    private void label(String caption, float x, float y, int size, int color) {
        fill(color);
        textSize(size);
        text(caption, x, y);
    }

    private void rightLabel(String caption, float x, float y, int size, int color) {
        textAlign(RIGHT, BASELINE);
        label(caption, x, y, size, color);
        textAlign(LEFT, BASELINE);
    }

    private record Plot(float x, float y, float width, float height) {
        float right() {
            return x + width;
        }

        float bottom() {
            return y + height;
        }

        float frequencyX(float hz, int minHz, int maxHz) {
            return x + width * (hz - minHz) / (maxHz - minHz);
        }
    }
}
