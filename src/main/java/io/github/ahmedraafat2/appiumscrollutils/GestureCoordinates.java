package io.github.ahmedraafat2.appiumscrollutils;

import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;

import java.util.Objects;

/** Calculates proportional touch points for a viewport or scroll-container rectangle. */
final class GestureCoordinates {
    private static final double TRAVEL_FRACTION = 0.65;

    private GestureCoordinates() { }

    /** Returns start and end viewport points, in that order. */
    static Point[] forScroll(Rectangle area, ScrollGesture.Direction direction) {
        Objects.requireNonNull(area, "area must not be null");
        Objects.requireNonNull(direction, "direction must not be null");
        int width = area.getWidth();
        int height = area.getHeight();
        if (width < 4 || height < 4) {
            throw new IllegalStateException("Scroll area is too small for a touch gesture");
        }

        int insetX = Math.max(1, (int) (width * (1.0 - TRAVEL_FRACTION) / 2.0));
        int insetY = Math.max(1, (int) (height * (1.0 - TRAVEL_FRACTION) / 2.0));
        int centerX = area.getX() + width / 2;
        int centerY = area.getY() + height / 2;
        int startX = centerX;
        int startY = centerY;
        int endX = centerX;
        int endY = centerY;

        switch (direction) {
            case DOWN:
                startY = area.getY() + height - insetY;
                endY = area.getY() + insetY;
                break;
            case UP:
                startY = area.getY() + insetY;
                endY = area.getY() + height - insetY;
                break;
            case LEFT:
                startX = area.getX() + insetX;
                endX = area.getX() + width - insetX;
                break;
            case RIGHT:
                startX = area.getX() + width - insetX;
                endX = area.getX() + insetX;
                break;
            default:
                throw new IllegalStateException("Unsupported direction: " + direction);
        }
        return new Point[]{new Point(startX, startY), new Point(endX, endY)};
    }
}
