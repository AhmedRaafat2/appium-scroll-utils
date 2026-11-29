package io.github.ahmedraafat2.appiumscrollutils;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;
import java.util.Objects;

/** Performs a fixed number of scroll gestures using W3C touch actions. */
public final class ScrollGesture {
    /** Direction the content moves. DOWN means the screen advances toward later content. */
    public enum Direction { DOWN, UP, LEFT, RIGHT }

    /** Approximate gesture durations. Actual device speed also depends on gesture distance. */
    public enum Speed {
        VERY_FAST(Duration.ofMillis(100)),
        FAST(Duration.ofMillis(250)),
        NORMAL(Duration.ofMillis(500)),
        SLIGHTLY_SLOW(Duration.ofMillis(750)),
        SLOW(Duration.ofMillis(1000));

        private final Duration duration;

        Speed(Duration duration) {
            this.duration = duration;
        }

        Duration duration() {
            return duration;
        }
    }

    private static final long PAUSE_BETWEEN_GESTURES_MS = 250;

    private final AppiumDriver driver;

    /**
     * Creates gesture helpers for the active Appium session.
     * @param driver active Appium session
     */
    public ScrollGesture(AppiumDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver must not be null");
    }

    /**
     * Performs one scroll over the app viewport.
     * @param direction direction the content moves
     * @param speed gesture duration preset
     */
    public void scroll(Direction direction, Speed speed) {
        perform(null, direction, speed);
    }

    /**
     * Performs one scroll within the given scrollable element.
     * @param container element that bounds the gesture
     * @param direction direction the content moves
     * @param speed gesture duration preset
     */
    public void scroll(WebElement container, Direction direction, Speed speed) {
        perform(Objects.requireNonNull(container, "container must not be null"), direction, speed);
    }

    /**
     * Performs exactly {@code count} scroll gestures over the app viewport.
     * Waits briefly after each gesture for the screen to settle.
     * @param direction direction the content moves
     * @param speed gesture duration preset
     * @param count number of gestures; must be at least one
     */
    public void scrollMultiple(Direction direction, Speed speed, int count) {
        scrollMultiple(null, direction, speed, count);
    }

    /**
     * Performs exactly {@code count} scroll gestures within the given scrollable element.
     * Waits briefly after each gesture for the screen to settle.
     * @param container element that bounds the gestures
     * @param direction direction the content moves
     * @param speed gesture duration preset
     * @param count number of gestures; must be at least one
     */
    public void scrollMultiple(WebElement container, Direction direction, Speed speed, int count) {
        if (count < 1) {
            throw new IllegalArgumentException("count must be >= 1");
        }
        if (container == null) {
            Objects.requireNonNull(direction, "direction must not be null");
            Objects.requireNonNull(speed, "speed must not be null");
        }
        for (int i = 0; i < count; i++) {
            perform(container, direction, speed);
            pauseBetweenGestures();
        }
    }

    private void perform(WebElement container, Direction direction, Speed speed) {
        Objects.requireNonNull(direction, "direction must not be null");
        Objects.requireNonNull(speed, "speed must not be null");
        Rectangle area = getArea(container);
        Point[] points = GestureCoordinates.forScroll(area, direction);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "scroll-finger");
        Sequence gesture = new Sequence(finger, 0);
        gesture.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), points[0].getX(), points[0].getY()));
        gesture.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        gesture.addAction(finger.createPointerMove(speed.duration(),
                PointerInput.Origin.viewport(), points[1].getX(), points[1].getY()));
        gesture.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(gesture));
    }

    private Rectangle getArea(WebElement container) {
        if (container != null) {
            return container.getRect();
        }
        Dimension size = driver.manage().window().getSize();
        return new Rectangle(new Point(0, 0), size);
    }

    private static void pauseBetweenGestures() {
        try {
            Thread.sleep(PAUSE_BETWEEN_GESTURES_MS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted between scroll gestures", exception);
        }
    }
}
