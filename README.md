# Lab 09 – Sound Visualization

Build one Java sketch that shows playback position, signal level, waveform, spectrum, and level history. Then compare two FFT window lengths on a recording with two nearby tones. All six tasks are required.

Complete the `TODO (Task N)` sections in order. Replace any `throw new UnsupportedOperationException(...)` at a TODO with your implementation. At the other TODOs, add the missing drawing, analysis, or input-handling code. Keep the existing method signatures and use the supplied checks to verify your work.

## Setup and Commands

Use **JDK 21 or later** and **Maven 3.9 or later**. Open the directory containing `pom.xml` as a Maven project. Run the commands from that directory. Maven resolves Processing Sound 2.4.0 from the project repository in `vendor/maven`, which includes the official JAR, license, and source archive. The first build uses Maven Central for Processing Core and JitPack for JSyn. [Processing Sound 2.4.0](https://github.com/processing/processing-sound/releases/tag/v2.4.0) · [Processing Core](https://github.com/processing/processing4/blob/main/core/README.md) · [JSyn](https://github.com/philburk/jsyn)

The sketch uses Java2D. To run it, you need a desktop session and an audio output visible to Java Sound. The numerical checks can run without either.

```bash
mvn clean compile
mvn -q compile exec:java -Dexec.args=--help
```

The starter compiles and shows the help immediately. Each task's commands recompile your changes. `--checkN` runs the numerical check for Task N and prints `Task N passed.` on success. A `TODO (Task N)` error identifies a stub that still needs work. `--taskN` opens the sketch with features from Tasks 1 through N so you can verify the drawing and controls.

In IntelliJ, run `cbsp.lab09.Main` with the same program argument and set the working directory to the project root.

### TODO locations

| Task | Files in `src/main/java/cbsp/lab09/` |
| --- | --- |
| [1. Timeline and playback position](#task-1--timeline-and-playback-position) | [Timeline.java](src/main/java/cbsp/lab09/Timeline.java), [SoundVisualization.java](src/main/java/cbsp/lab09/SoundVisualization.java) |
| [2. Play, pause, and seek](#task-2--play-pause-and-seek) | `Timeline.java`, `SoundVisualization.java` |
| [3. Signal level and waveform](#task-3--signal-level-and-waveform) | [SignalAnalysis.java](src/main/java/cbsp/lab09/SignalAnalysis.java), `SoundVisualization.java` |
| [4. Frequency spectrum](#task-4--frequency-spectrum) | `SignalAnalysis.java`, `SoundVisualization.java` |
| [5. Level history](#task-5--level-history) | `SignalAnalysis.java`, `SoundVisualization.java` |
| [6. Comparing two FFT window lengths](#task-6--comparing-two-fft-window-lengths) | `SignalAnalysis.java` |

### Recordings

| Input in `media/` | Contents |
| --- | --- |
| `sound-visualization-demo.wav` | Five seconds of silence, two levels of a 937.5 Hz tone, and a musical phrase. The tone is quiet at 1.00 s and loud at 1.60 s. |
| `close-tones.wav` | Two seconds with tones at 937.5 Hz and 984.375 Hz. Both have an amplitude of about 0.30 near the middle of the file. |

Both recordings are 16-bit mono PCM WAV files sampled at 48 kHz.

## Task 1 – Timeline and Playback Position

**Goal.** Move a circular playhead along the timeline according to the current position in the recording.

**Your work in `Timeline.java` and `SoundVisualization.java`.** Calculate the playhead position and draw the timeline.

1. In `positionX`, derive the fraction of the recording played using the position and duration in seconds. Limit it to 0–1, then use the track width and left edge to convert it to an x-coordinate.
2. In `drawTimeline()`, use `line()` to draw the track from `TRACK_LEFT` to `TRACK_RIGHT` at `TRACK_Y`. Draw a second line from the left edge to the playhead using the supplied accent stroke.
3. Use `circle()` to draw a playhead 14 pixels in diameter at the x-coordinate returned by `positionX()` and at `TRACK_Y`.

**Supplied setup.** The sketch loads the demo with `SoundFile`, reads its current position during drawing, and displays the position and duration in seconds. `--task1` starts playback when the window opens.

`updatePlayhead()` synchronizes the sketch with the audio player. During playback it reads the current time in seconds from `sound.position()`. When the player reaches the end, it clears `playing` and sets `playhead` to the recording's duration, keeping the circle at the right edge. During a pause it preserves the stored time, including a position chosen by a click. `draw()` calls it before drawing. Task 2 also calls it before toggling playback or seeking so those actions use the current playback state.

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check1
mvn -q compile exec:java -Dexec.args=--task1
```

The check verifies the start, midpoint, and end of a test timeline. In the sketch, the playhead should be halfway across at 2.50 s and stay at the right edge when playback finishes.

## Task 2 – Play, Pause, and Seek

**Goal.** Use the space bar to play or pause and a click on the track to move to another time.

**Your work in `Timeline.java` and `SoundVisualization.java`.** Complete `timeAtX`, `togglePlayback`, `seek`, `keyReleased`, and `mousePressed`.

1. In `timeAtX`, calculate the fraction of the way along the track from the mouse x-coordinate. Limit it to 0–1 before converting it to seconds.
2. In `togglePlayback`, pause an active player and retain its position. Resume from that position on the next press. If the recording has ended, cue the start before playing.
3. In `seek`, convert the target time to a valid audio frame using the supplied `Timeline.seekFrame`. During playback use `jumpFrame` to continue immediately at the target. During a pause use `cueFrame` so playback starts at the target on the next press of Space. Update the displayed playhead in either case.
4. In `keyReleased`, call `togglePlayback()` when `key` is the space character (`' '`), the sketch is running Task 2 or later, and `comparing` is false. Processing calls this method when the key is released.
5. In `mousePressed`, call `seek(mouseX)` for the left mouse button (`mouseButton == LEFT`) in the playback view of Task 2 or later. Accept clicks within 8 pixels of the track's horizontal span and within 16 pixels of `TRACK_Y` vertically. Use `TRACK_LEFT` and `TRACK_RIGHT` for the endpoints.

**Supplied setup.** The sketch opens paused from Task 2 onward. The `F` shortcut for the FFT comparison in Task 6 is already in `keyReleased`.

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check2
mvn -q compile exec:java -Dexec.args=--task2
```

The check verifies the time at several x-coordinates and the track endpoints. In the sketch, try these actions.

| Action | Expected result |
| --- | --- |
| Click the middle of the track while paused. | The time moves to about 2.50 s and the recording stays silent. |
| Press Space after the click. | Playback starts at about 2.50 s. |
| Click near 1.60 s during playback. | The louder tone plays immediately. |
| Press Space twice, with a pause between presses. | The playhead holds during the pause and resumes from that point. |
| While paused, press another key, right-click the track, or click outside it. | The time stays fixed and the recording stays paused. |
| Let the recording end, then press Space. | Playback restarts from the beginning. |

## Task 3 – Signal Level and Waveform

**Goal.** Read a recent block of audio from the playing recording. Use the same block to draw sample amplitudes and calculate the signal level.

**Your work in `SoundVisualization.java` and `SignalAnalysis.java`.** Set up and read the waveform analyzer, complete `rms` and `waveformY`, and draw the signal level and waveform.

1. In `setup()`, create a `Waveform` with the current sketch (`this`) and `SignalAnalysis.LIVE_WINDOW` (2048 samples). Connect it to the `SoundFile` using its `input` method.
2. In `draw()`, call `analyze()` to fill `waveform.data` with the latest 2048 audio samples in time order. The sketch uses that array for both RMS and the waveform.
3. In `rms`, compute the root mean square over the interval from `from` inclusive to `to` exclusive. Square each sample, take the mean of the squares, and take its square root.
4. In `waveformY`, map a sample of zero to `zeroY`. Positive samples go up and negative samples go down on the screen. Use `pixelsPerUnit` to scale the displacement.
5. In `drawLevel()`, draw a circle centered at (104, 308) with a diameter of 126 times the RMS.
6. In `drawWaveform()`, use `beginShape()`, one `vertex()` per sample in time order, and `endShape()`. Map sample index `i` across `plot.width()` using `i / samples.length` as a floating-point fraction. Use `waveformY` for the vertical coordinate, with half the plot height as `pixelsPerUnit`.

**Supplied setup.** The sketch draws the waveform axes and zero line. The horizontal axis spans about 42.7 ms.

Processing Sound 2.4.0 sends half the level of a centered mono signal to each output channel. The sketch restores the mono level in both live analysis arrays so their values can be compared with the source recording. [Processing Sound mono routing](https://github.com/processing/processing-sound/blob/v2.4.0/src/processing/sound/JSynProcessor.java)

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check3
mvn -q compile exec:java -Dexec.args=--task3
```

Press **Space** to play. At about 0.4 s the waveform follows the zero line and the circle is at its smallest. Around 1.00 s and 1.60 s the samples alternate between positive and negative values. The check reports RMS values of about 0.177 and 0.460 for those times, so the circle should be larger at 1.60 s.

## Task 4 – Frequency Spectrum

**Goal.** Draw a live magnitude spectrum on fixed axes and compare the two levels of the same tone.

**Your work in `SoundVisualization.java` and `SignalAnalysis.java`.** Set up and read the FFT analyzer, complete `binFrequency` and `magnitudeHeight`, and draw the spectrum bars.

1. In `setup()`, allocate `spectrum` as a `float` array with `SignalAnalysis.LIVE_WINDOW / 2` elements. The 2048-sample window corresponds to 1024 magnitudes.
2. Create an `FFT` with the current sketch (`this`) and `spectrum.length`, then connect it to the `SoundFile` using its `input` method.
3. In `draw()`, use `analyze(spectrum)` to fill the array with the current FFT magnitudes. `spectrum[k]` is the magnitude of bin `k`.
4. In `binFrequency`, use **fₖ = k · fₛ / N** to convert bin `k` to hertz, where `fₛ` is the analysis sample rate and `N` is the window length in samples.
5. In `magnitudeHeight`, convert a magnitude into a bar height using the fixed vertical range 0 to `SPECTRUM_MAX` (0.8). Limit the result to the height of the plot. A magnitude of 0.4 takes up half the plot at this scale.
6. In `drawLiveSpectrum()`, draw one `rect()` per bin below `maxHz`. Use `plot.frequencyX()` to place the bar and find the next bin's x-coordinate, limiting it to the right edge of the plot. Use the distance between those x-coordinates for the width and `magnitudeHeight()` for the height. Set the rectangle's top to the plot bottom minus its height so the bar grows upward.

**Supplied setup.** The sketch draws the spectrum axes and labels from 0 to 2500 Hz.

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check4
mvn -q compile exec:java -Dexec.args=--task4
```

Press **Space** to play. At about 1.00 s and 1.60 s the largest magnitude is in bin 40, which corresponds to 937.5 Hz at 48 kHz. The second peak should be taller on the same scale. In the musical phrase after around 2.1 s, energy is spread across several frequencies.

## Task 5 – Level History

**Goal.** Show where the recording is quiet or loud and highlight the interval under the playhead.

**Your work in `SignalAnalysis.java` and `SoundVisualization.java`.** Complete `history` and `historyIndex`, then draw the level history in `drawHistory()`.

1. Divide the recording into consecutive 100 ms intervals. At 48 kHz, each full interval has 4800 samples. If the last interval is shorter, use the samples it contains.
2. Calculate the RMS for each interval using the method from Task 3. Return the values in recording order.
3. Select an interval from the current playback frame. Limit the index to the available range so the last circle can remain selected when playback ends.
4. For each interval, use its index to find its row and column in a grid of `HISTORY_COLUMNS` (ten) positions per row. Use `gridLeft`, `firstRowY`, `columnWidth`, and `rowHeight` to place the circle at the center of its column on the row.
5. At each position, draw a small marker so silent intervals are visible, then draw a circle with a diameter of 46 times the interval's RMS. For the selected interval, draw an unfilled ring centered at the same position.

**Supplied setup.** The sketch reads the recording and computes the history once during `setup()`. It supplies the row labels and grid dimensions.

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check5
mvn -q compile exec:java -Dexec.args=--task5
```

The history contains 50 positions in five rows, with small markers in the silent opening and larger circles during the loud tone. Click around 2.50 s while paused. The ring should move to the sixth circle in the third row while all circle diameters stay fixed. For an additional visual check, change `frameRate(60)` to `frameRate(30)` in `setup()`, recompile, and confirm that the history has the same layout and diameters.

## Task 6 – Comparing Two FFT Window Lengths

**Goal.** Compare how well a short and a long window separate two nearby frequencies.

**Your work in `SignalAnalysis.java`.** Complete `windowSpectrum`. The sketch calls the method for windows of 512 and 4096 samples centered at 1.00 s in `close-tones.wav`.

1. Copy the `windowLength` samples starting at `centerFrame - windowLength / 2` into a separate array. Multiply sample `i` by the periodic Hann weight **0.5 − 0.5 · cos(2πi / N)**.
2. Pass the weighted samples to `FFT.analyzeSample` and request `windowLength / 2` magnitudes. This method transforms its input array in place.

Use the returned magnitudes directly. With the library versions used here, the factor of two applied by Processing Sound balances the Hann window’s mean weight of 0.5 for bin-centered tones. Both plots already share the same frequency and magnitude limits. [Processing Sound FFT source](https://github.com/processing/processing-sound/blob/v2.4.0/src/processing/sound/FFT.java)

### Run and verify

```bash
mvn -q compile exec:java -Dexec.args=--check6
mvn -q compile exec:java -Dexec.args=--task6
```

Press **F** to display the two spectra. The short window shows one broad peak. The long window resolves two peaks near 937.5 Hz and 984.4 Hz. Press **F** again to return to the waveform and playback controls.

Calculate the duration and bin spacing of each window at 48 kHz. Explain which plot lets you distinguish the tones and which window would better localize the start of a brief sound.
