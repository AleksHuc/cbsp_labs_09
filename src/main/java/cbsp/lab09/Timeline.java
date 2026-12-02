package cbsp.lab09;

final class Timeline {
    private Timeline() { }

    static float positionX(float seconds, float duration, float left, float right) {
        // TODO (Task 1): map the playback time to the horizontal track.
        throw new UnsupportedOperationException("TODO (Task 1): map the playback time to the horizontal track.");
    }

    static float timeAtX(float mouseX, float left, float right, float duration) {
        // TODO (Task 2): map the cursor back to a time in the recording.
        throw new UnsupportedOperationException("TODO (Task 2): map the cursor back to a time in the recording.");
    }

    static int seekFrame(float seconds, int sampleRate, int frameCount) {
        return Math.clamp(Math.round(seconds * sampleRate), 0, frameCount - 1);
    }
}
