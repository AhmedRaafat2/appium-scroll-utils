package io.github.ahmedraafat2.appiumscrollutils;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScrollResultTest {
    @Test
    void reportsTargetFoundAndGestureCount() {
        WebElement element = (WebElement) Proxy.newProxyInstance(
                WebElement.class.getClassLoader(), new Class<?>[]{WebElement.class},
                (proxy, method, args) -> null);
        ScrollResult result = new ScrollResult(element, 2, ScrollResult.StopReason.TARGET_FOUND);

        assertTrue(result.isFound());
        assertTrue(result.getElement().isPresent());
        assertEquals(2, result.getSwipesPerformed());
        assertEquals(ScrollResult.StopReason.TARGET_FOUND, result.getStopReason());
    }

    @Test
    void reportsWhenSearchReachedItsSwipeLimit() {
        ScrollResult result = new ScrollResult(null, 20, ScrollResult.StopReason.MAX_SWIPES_REACHED);

        assertFalse(result.isFound());
        assertEquals(20, result.getSwipesPerformed());
        assertEquals(ScrollResult.StopReason.MAX_SWIPES_REACHED, result.getStopReason());
    }
}
