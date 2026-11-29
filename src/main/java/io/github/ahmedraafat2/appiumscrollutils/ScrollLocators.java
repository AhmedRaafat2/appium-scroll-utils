package io.github.ahmedraafat2.appiumscrollutils;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

/** Convenience locators for text shared by Android/iOS accessibility trees and image templates. */
public final class ScrollLocators {
    private ScrollLocators() { }

    /**
     * Matches exact visible text/accessibility labels in native Android and iOS element trees.
     * Prefer an accessibility ID locator when the app exposes a stable one.
     * @param text exact text or accessibility label to locate
     * @return an XPath locator usable by the active native driver
     */
    public static By text(String text) {
        Objects.requireNonNull(text, "text must not be null");
        String literal = xpathLiteral(text);
        return By.xpath("//*[@text=" + literal
                + " or @content-desc=" + literal
                + " or @label=" + literal
                + " or @name=" + literal
                + " or @value=" + literal + "]");
    }

    /**
     * Creates an Appium image locator from a cropped template file.
     * Appium's Images plugin must be installed and enabled on the server.
     * @param template path to a cropped template image
     * @return an Appium image locator
     * @throws IOException if the template file cannot be read
     */
    public static By image(Path template) throws IOException {
        Objects.requireNonNull(template, "template must not be null");
        return AppiumBy.image(Base64.getEncoder().encodeToString(Files.readAllBytes(template)));
    }

    static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        String[] parts = value.split("'", -1);
        List<String> literals = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            literals.add("'" + parts[i] + "'");
            if (i < parts.length - 1) {
                literals.add("\"'\"");
            }
        }
        return "concat(" + String.join(",", literals) + ")";
    }
}
