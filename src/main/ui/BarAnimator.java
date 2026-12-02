package ui;

import javax.swing.*;
import java.util.function.IntConsumer;

/**
 * Utility class for smoothly animating JProgressBar values.
 * Runs animation on a background thread, updates UI on EDT via SwingUtilities.invokeLater.
 */
public class BarAnimator {

    private static final int FRAMES = 20;        // ~330ms at 60fps
    private static final int FRAME_DELAY_MS = 16; // ~60fps
    private static final float LERP_FACTOR = 0.15f;

    /**
     * Animate a progress bar from its current animated value to a target value.
     *
     * @param bar The progress bar to animate
     * @param currentAnimated The last known animated value (or -1 for first time)
     * @param targetValue The target value to animate to
     * @param maxValue The maximum value of the bar
     * @param label The label prefix (e.g., "HP" or "Mana")
     * @param animatedValueSetter Callback to update the stored animated value
     */
    public static void animateBar(
            final JProgressBar bar,
            final int currentAnimated,
            final int targetValue,
            final int maxValue,
            final String label,
            final IntConsumer animatedValueSetter) {

        // If first time (animated value is -1), set directly
        if (currentAnimated == -1) {
            setBar(bar, targetValue, maxValue, label);
            animatedValueSetter.accept(targetValue);
            return;
        }

        // If already at target, just update
        if (currentAnimated == targetValue) {
            setBar(bar, targetValue, maxValue, label);
            return;
        }

        // Animate in background thread
        new Thread(() -> {
            int current = currentAnimated;
            for (int i = 0; i < FRAMES; i++) {
                // Lerp towards target
                current += Math.round((targetValue - current) * LERP_FACTOR);

                // Clamp to target
                if ((targetValue > currentAnimated && current >= targetValue) ||
                    (targetValue < currentAnimated && current <= targetValue)) {
                    current = targetValue;
                }

                final int displayValue = current;

                // Update UI on EDT
                SwingUtilities.invokeLater(() -> {
                    setBar(bar, displayValue, maxValue, label);
                });

                try {
                    Thread.sleep(FRAME_DELAY_MS);
                } catch (InterruptedException e) {
                    break;
                }

                // Check if we've reached target
                if (displayValue == targetValue) {
                    break;
                }
            }
            // Update our stored animated value
            SwingUtilities.invokeLater(() -> animatedValueSetter.accept(targetValue));
        }).start();
    }

    /**
     * Set a progress bar to a specific value immediately (no animation).
     */
    public static void setBarDirect(JProgressBar bar, int value, int max, String label) {
        setBar(bar, value, max, label);
    }

    /**
     * Force a progress bar to its actual value and repaint immediately.
     * Useful before showing modal dialogs that block the EDT.
     */
    public static void forceBarToValue(JProgressBar bar, int value, int max, String label) {
        setBar(bar, value, max, label);
        bar.paintImmediately(bar.getBounds());
    }

    // Helper to set bar properties
    private static void setBar(JProgressBar bar, int value, int max, String label) {
        bar.setMaximum(max);
        bar.setValue(value);
        bar.setString(label + " " + value + "/" + max);
    }
}