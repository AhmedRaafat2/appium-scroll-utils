package io.github.ahmedraafat2.appiumscrollutils;

import org.openqa.selenium.WebElement;

import java.util.Optional;
import java.util.Objects;

/** Describes whether a target was found and how the search stopped. */
/** Describes whether a scroll search found its target and why it stopped. */
public final class ScrollResult {
    /** Outcomes from a bounded target search. */
    public enum StopReason { TARGET_FOUND, MAX_SWIPES_REACHED }

    private final WebElement element;
    private final int swipesPerformed;
    private final StopReason stopReason;

    ScrollResult(WebElement element, int swipesPerformed, StopReason stopReason) {
        this.stopReason = Objects.requireNonNull(stopReason, "stopReason must not be null");
        if ((stopReason == StopReason.TARGET_FOUND) != (element != null)) {
            throw new IllegalArgumentException("TARGET_FOUND must have an element, and other reasons must not");
        }
        if (swipesPerformed < 0) {
            throw new IllegalArgumentException("swipesPerformed must be >= 0");
        }
        this.element = element;
        this.swipesPerformed = swipesPerformed;
    }

    /**
     * Returns whether a matching element was found.
     * @return true when the target was found
     */
    public boolean isFound() {
        return element != null;
    }

    /**
     * Returns the matching element, or empty when the search ended without a match.
     * @return the matching element, if found
     */
    public Optional<WebElement> getElement() {
        return Optional.ofNullable(element);
    }

    /**
     * Returns the number of scroll gestures performed by the search.
     * @return number of gestures performed
     */
    public int getSwipesPerformed() {
        return swipesPerformed;
    }

    /**
     * Returns why the search stopped.
     * @return the stop reason
     */
    public StopReason getStopReason() {
        return stopReason;
    }
}
