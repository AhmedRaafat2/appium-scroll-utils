package io.github.ahmedraafat2.appiumscrollutils;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Scrolls a screen or scrollable element until a locator becomes visible.
 * A new instance can be configured with {@link #builder(AppiumDriver)}.
 */
public final class ScrollUntilVisible {
    private static final long PAUSE_BETWEEN_SWIPES_MS = 250;

    private final AppiumDriver driver;
    private final WebElement container;
    private final By containerLocator;
    private final ScrollGesture.Direction direction;
    private final ScrollGesture.Speed speed;
    private final int maxSwipes;

    private ScrollUntilVisible(Builder builder) {
        this.driver = builder.driver;
        this.container = builder.container;
        this.containerLocator = builder.containerLocator;
        this.direction = builder.direction;
        this.speed = builder.speed;
        this.maxSwipes = builder.maxSwipes;
    }

    /**
     * Starts configuring a scroll search for an Appium session.
     * @param driver active Appium session
     * @return a builder with sensible defaults
     */
    public static Builder builder(AppiumDriver driver) {
        return new Builder(driver);
    }

    /**
     * Searches using the default swipe limit and selected direction and speed.
     * @param driver active Appium session
     * @param locator locator for the target element
     * @param direction direction the content moves
     * @param speed gesture speed preset
     * @return result with the found element, attempt count, and stop reason
     */
    public static ScrollResult search(AppiumDriver driver, By locator,
                                       ScrollGesture.Direction direction,
                                       ScrollGesture.Speed speed) {
        return builder(driver).direction(direction).speed(speed).build().findResult(locator);
    }

    /**
     * Finds a target using the default swipe limit and the selected direction and speed.
     * @param driver active Appium session
     * @param locator locator for the target element
     * @param direction direction the content moves
     * @param speed gesture speed preset
     * @return matching element, or an empty optional
     */
    public static Optional<WebElement> find(AppiumDriver driver, By locator,
                                             ScrollGesture.Direction direction,
                                             ScrollGesture.Speed speed) {
        return builder(driver).direction(direction).speed(speed).build().find(locator);
    }

    /**
     * Finds a target or throws if it remains missing after the default swipe limit.
     * @param driver active Appium session
     * @param locator locator for the target element
     * @param direction direction the content moves
     * @param speed gesture speed preset
     * @return matching element
     * @throws NoSuchElementException if the target was not found
     */
    public static WebElement findOrThrow(AppiumDriver driver, By locator,
                                          ScrollGesture.Direction direction,
                                          ScrollGesture.Speed speed) {
        return builder(driver).direction(direction).speed(speed).build().findOrThrow(locator);
    }

    /**
     * Returns the first displayed match, or empty if it was not found after maxSwipes.
     * The locator is checked before the first swipe and after every swipe.
     *
     * @param locator Selenium or Appium locator for the target
     * @return the first displayed match, or an empty optional
     */
    public Optional<WebElement> find(By locator) {
        return findResult(locator).getElement();
    }

    /**
     * Searches for a locator and reports the target result and number of swipes used.
     * @param locator locator for the target element
     * @return search outcome and swipe count
     */
    public ScrollResult findResult(By locator) {
        Objects.requireNonNull(locator, "locator must not be null");
        Optional<WebElement> found = findDisplayed(locator);
        int swipesPerformed = 0;
        while (!found.isPresent() && swipesPerformed < maxSwipes) {
            performSwipe();
            swipesPerformed++;
            pause();
            found = findDisplayed(locator);
        }
        ScrollResult.StopReason reason = found.isPresent()
                ? ScrollResult.StopReason.TARGET_FOUND
                : ScrollResult.StopReason.MAX_SWIPES_REACHED;
        return new ScrollResult(found.orElse(null), swipesPerformed, reason);
    }

    /**
     * Same as {@link #find(By)}, but throws if the target is not found.
     *
     * @param locator Selenium or Appium locator for the target
     * @return the first displayed match
     * @throws NoSuchElementException if the target is still missing after the configured swipes
     */
    public WebElement findOrThrow(By locator) {
        ScrollResult result = findResult(locator);
        return result.getElement().orElseThrow(() -> new NoSuchElementException(
                "Could not find " + locator + " after " + result.getSwipesPerformed() + " swipes"));
    }

    private Optional<WebElement> findDisplayed(By locator) {
        WebElement resolvedContainer = findContainer();
        if (containerLocator != null && resolvedContainer == null) {
            return Optional.empty();
        }
        SearchContext scope = resolvedContainer == null ? driver : resolvedContainer;
        List<WebElement> elements = scope.findElements(locator);
        for (WebElement element : elements) {
            try {
                if (element.isDisplayed()) {
                    return Optional.of(element);
                }
            } catch (StaleElementReferenceException ignored) {
                // Virtualized lists may replace an item while the screen settles; retry after the next swipe.
            }
        }
        return Optional.empty();
    }

    private void performSwipe() {
        Rectangle area = getArea();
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

    private Rectangle getArea() {
        WebElement resolvedContainer = findContainer();
        if (resolvedContainer != null) {
            return resolvedContainer.getRect();
        }
        if (containerLocator != null) {
            throw new NoSuchElementException("Scrollable container not found: " + containerLocator);
        }
        Dimension size = driver.manage().window().getSize();
        return new Rectangle(new Point(0, 0), size);
    }

    private WebElement findContainer() {
        if (container != null) {
            return container;
        }
        if (containerLocator == null) {
            return null;
        }
        for (WebElement candidate : driver.findElements(containerLocator)) {
            try {
                if (candidate.isDisplayed()) {
                    return candidate;
                }
            } catch (StaleElementReferenceException ignored) {
                // Re-resolve the container on the next search/gesture.
            }
        }
        return null;
    }

    private void pause() {
        try {
            Thread.sleep(PAUSE_BETWEEN_SWIPES_MS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting between scroll gestures", exception);
        }
    }

    public static final class Builder {
        private final AppiumDriver driver;
        private WebElement container;
        private By containerLocator;
        private ScrollGesture.Direction direction = ScrollGesture.Direction.DOWN;
        private ScrollGesture.Speed speed = ScrollGesture.Speed.NORMAL;
        private int maxSwipes = 20;

        private Builder(AppiumDriver driver) {
            this.driver = Objects.requireNonNull(driver, "driver must not be null");
        }

        /**
         * Restricts scrolling and target lookup to this scrollable element.
         * @param container scrollable element
         * @return this builder
         */
        public Builder within(WebElement container) {
            this.container = Objects.requireNonNull(container, "container must not be null");
            this.containerLocator = null;
            return this;
        }

        /**
         * Restricts scrolling to a container that is re-found from this locator before each swipe.
         * @param containerLocator locator for the scrollable container
         * @return this builder
         */
        public Builder within(By containerLocator) {
            this.containerLocator = Objects.requireNonNull(containerLocator, "containerLocator must not be null");
            this.container = null;
            return this;
        }

        /**
         * Selects the direction in which content should move.
         * @param direction content movement direction
         * @return this builder
         */
        public Builder direction(ScrollGesture.Direction direction) {
            this.direction = Objects.requireNonNull(direction, "direction must not be null");
            return this;
        }

        /**
         * Selects a named gesture speed. Defaults to {@link ScrollGesture.Speed#NORMAL}.
         * @param speed gesture speed preset
         * @return this builder
         */
        public Builder speed(ScrollGesture.Speed speed) {
            this.speed = Objects.requireNonNull(speed, "speed must not be null");
            return this;
        }

        /**
         * Sets the maximum number of swipes. Zero checks the current viewport only.
         * @param maxSwipes non-negative swipe limit
         * @return this builder
         */
        public Builder maxSwipes(int maxSwipes) {
            if (maxSwipes < 0) {
                throw new IllegalArgumentException("maxSwipes must be >= 0");
            }
            this.maxSwipes = maxSwipes;
            return this;
        }

        /**
         * Builds the configured scroll search.
         * @return configured scroll search
         */
        public ScrollUntilVisible build() {
            return new ScrollUntilVisible(this);
        }
    }
}
