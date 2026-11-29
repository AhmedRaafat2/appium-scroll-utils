package io.github.ahmedraafat2.appiumscrollutils;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GestureCoordinatesTest {
    @Test
    void mapsAllDirectionsToContentMovement() {
        Rectangle area = new Rectangle(new Point(10, 20), new Dimension(400, 800));

        assertPoints(area, ScrollGesture.Direction.DOWN, new Point(210, 680), new Point(210, 160));
        assertPoints(area, ScrollGesture.Direction.UP, new Point(210, 160), new Point(210, 680));
        assertPoints(area, ScrollGesture.Direction.LEFT, new Point(80, 420), new Point(340, 420));
        assertPoints(area, ScrollGesture.Direction.RIGHT, new Point(340, 420), new Point(80, 420));
    }

    @Test
    void recalculatesGesturePointsForDifferentScreenAndContainerSizes() {
        Point[] large = GestureCoordinates.forScroll(
                new Rectangle(new Point(0, 0), new Dimension(400, 800)),
                ScrollGesture.Direction.DOWN);
        Point[] small = GestureCoordinates.forScroll(
                new Rectangle(new Point(5, 7), new Dimension(200, 400)),
                ScrollGesture.Direction.DOWN);

        assertNotEquals(large[0], small[0]);
        assertEquals(520, large[0].getY() - large[1].getY());
        assertEquals(260, small[0].getY() - small[1].getY());
    }

    @Test
    void rejectsAreasTooSmallForTouchGestures() {
        Rectangle area = new Rectangle(new Point(0, 0), new Dimension(3, 100));
        assertThrows(IllegalStateException.class,
                () -> GestureCoordinates.forScroll(area, ScrollGesture.Direction.DOWN));
    }

    private static void assertPoints(Rectangle area, ScrollGesture.Direction direction,
                                     Point expectedStart, Point expectedEnd) {
        Point[] actual = GestureCoordinates.forScroll(area, direction);
        assertEquals(expectedStart, actual[0]);
        assertEquals(expectedEnd, actual[1]);
    }
}
