package cbsp.lab09;

import processing.sound.FFT;

final class SignalAnalysis {
    static final int LIVE_WINDOW = 2048;
    static final int SHORT_WINDOW = 512;
    static final int LONG_WINDOW = 4096;
    static final float SPECTRUM_MAX = 0.8f;

    private SignalAnalysis() { }

    static float rms(float[] samples, int from, int to) {
        // TODO (Task 3): calculate RMS over the half-open interval [from, to).
        throw new UnsupportedOperationException("TODO (Task 3): calculate RMS over the half-open interval [from, to).");
    }

    static float waveformY(float sample, float zeroY, float pixelsPerUnit) {
        // TODO (Task 3): map sample amplitude to Processing's vertical axis.
        throw new UnsupportedOperationException("TODO (Task 3): map sample amplitude to Processing's vertical axis.");
    }

    static float binFrequency(int bin, int sampleRate, int windowLength) {
        // TODO (Task 4): convert an FFT bin index to hertz.
        throw new UnsupportedOperationException("TODO (Task 4): convert an FFT bin index to hertz.");
    }

    static float magnitudeHeight(float magnitude, float plotHeight) {
        // TODO (Task 4): scale the bar height using the same fixed scale in every frame.
        throw new UnsupportedOperationException("TODO (Task 4): scale the bar height using the same fixed scale in every frame.");
    }

    static float[] history(float[] samples, int sampleRate) {
        // TODO (Task 5): calculate a separate RMS value for every 100-ms interval.
        throw new UnsupportedOperationException("TODO (Task 5): calculate a separate RMS value for every 100-ms interval.");
    }

    static int historyIndex(int frame, int sampleRate, int intervalCount) {
        // TODO (Task 5): choose the history interval that contains the current frame.
        throw new UnsupportedOperationException("TODO (Task 5): choose the history interval that contains the current frame.");
    }

    static float[] windowSpectrum(float[] samples, int centerFrame, int windowLength) {
        // TODO (Task 6): analyze a centered block with a Hann window.
        throw new UnsupportedOperationException("TODO (Task 6): analyze a centered block with a Hann window.");
    }
}
