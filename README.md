# Appium Scroll Utils

A small Java library for Appium swipe gestures and scrolling until a target becomes visible. It uses W3C pointer actions, so the scrolling loop works with Appium drivers on Android and iOS.

The target-search implementation sends standard W3C touch gestures, checks the locator, then repeats up to the configured limit. Use locators supported by the active platform, such as accessibility IDs for portable app controls.

## Install

```xml
<dependency>
  <groupId>io.github.ahmedraafat2</groupId>
  <artifactId>appium-scroll-utils</artifactId>
  <version>1.1.0</version>
</dependency>
```

## 1. Scroll a set number of times

`ScrollGesture` scrolls vertically or horizontally, in the requested content direction, with a selected speed and count:

```java
import io.github.ahmedraafat2.appiumscrollutils.ScrollGesture;

ScrollGesture scroll = new ScrollGesture(driver);
scroll.scrollMultiple(ScrollGesture.Direction.DOWN, ScrollGesture.Speed.FAST, 4);
scroll.scrollMultiple(ScrollGesture.Direction.LEFT, ScrollGesture.Speed.NORMAL, 2);
```

`DOWN` means the content moves down the page (the finger moves up); `LEFT` means the content moves left. Available speeds are `VERY_FAST`, `FAST`, `NORMAL`, `SLIGHTLY_SLOW`, and `SLOW`. The gesture coordinates are calculated from the current screen size, so you do not need to provide percentages or coordinates. To keep the gesture inside a particular scrollable control, pass its element as the first argument:

```java
scroll.scrollMultiple(listElement, ScrollGesture.Direction.DOWN,
    ScrollGesture.Speed.NORMAL, 3);
```

## 2–3. Scroll until text or an element is visible

Pass any Selenium/Appium `By` locator. The utility checks the current screen first, swipes only when needed, and checks again after each swipe. It returns an `Optional<WebElement>`; `findOrThrow` is available when a missing target should fail the test.

```java
import io.github.ahmedraafat2.appiumscrollutils.ScrollUntilVisible;
import io.github.ahmedraafat2.appiumscrollutils.ScrollGesture;
import io.github.ahmedraafat2.appiumscrollutils.ScrollLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;

WebElement result = ScrollUntilVisible.findOrThrow(
    driver,
    ScrollLocators.text("Continue"),
    ScrollGesture.Direction.DOWN,
    ScrollGesture.Speed.NORMAL);
```

`ScrollLocators.text` matches exact text or accessibility labels in native Android and iOS trees. For the most reliable matching, prefer an app-provided accessibility ID when available. Scrolling can be restricted to a specific scrollable container; using a locator lets the helper re-find that container after each swipe:

```java
import io.github.ahmedraafat2.appiumscrollutils.ScrollUntilVisible;
import io.github.ahmedraafat2.appiumscrollutils.ScrollGesture;
import io.github.ahmedraafat2.appiumscrollutils.ScrollLocators;
import io.appium.java_client.AppiumBy;
import java.util.Optional;
import org.openqa.selenium.WebElement;

Optional<WebElement> target = ScrollUntilVisible.builder(driver)
    .within(AppiumBy.id("results-list"))
    .direction(ScrollGesture.Direction.DOWN)
    .speed(ScrollGesture.Speed.FAST)
    .build()
    .find(ScrollLocators.text("target"));
```

When you need a reason and count instead of an optional element, use `search` and inspect its result:

```java
import io.github.ahmedraafat2.appiumscrollutils.ScrollUntilVisible;
import io.github.ahmedraafat2.appiumscrollutils.ScrollGesture;
import io.github.ahmedraafat2.appiumscrollutils.ScrollLocators;
import io.github.ahmedraafat2.appiumscrollutils.ScrollResult;
import org.openqa.selenium.WebElement;

ScrollResult result = ScrollUntilVisible.search(
    driver,
    ScrollLocators.text("target"),
    ScrollGesture.Direction.DOWN,
    ScrollGesture.Speed.NORMAL);

if (result.isFound()) {
    result.getElement().ifPresent(WebElement::click);
} else {
    System.out.println("Stopped after " + result.getSwipesPerformed()
        + " swipes: " + result.getStopReason());
}
```

## 4. Scroll until an image appears

`ScrollLocators.image` accepts a path to the cropped template and creates an Appium image locator. Appium's Images plugin must be installed and enabled on the server for image matching.

```bash
appium plugin install images
appium --use-plugins=images
```

```java
// The enclosing test method declares: throws IOException
import java.nio.file.Path;
import java.util.Optional;
import org.openqa.selenium.WebElement;
import io.github.ahmedraafat2.appiumscrollutils.ScrollUntilVisible;
import io.github.ahmedraafat2.appiumscrollutils.ScrollGesture;
import io.github.ahmedraafat2.appiumscrollutils.ScrollLocators;

Optional<WebElement> image = ScrollUntilVisible.find(
    driver,
    ScrollLocators.image(Path.of("src/test/resources/target-card.png")),
    ScrollGesture.Direction.DOWN,
    ScrollGesture.Speed.NORMAL);
```

Use a cropped image of the card or visual region you want to match, rather than a full-screen screenshot with unrelated content. Appium matches the template against each current screen; this library repeats the search and scroll. Appium's Images plugin must be installed and enabled on the server. The plugin provides a configurable image-match threshold, so image scaling, dynamic text, animations, or theme changes can affect whether a match is found. This library does not implement its own image recognition.

## Gesture options

`ScrollGesture.Direction` describes the direction the content moves, not the finger. The target search defaults to at most 20 attempts and checks the current screen before moving. Speed and gesture size use named defaults; the library calculates the touch points from the current viewport or the container's rectangle on each swipe. `within(element)` or `within(locator)` limits both the gesture and locator search to that scrollable element.

The text helper is for native accessibility trees; in a WebView, pass a Selenium locator for the active web context. Image search requires Appium's Images plugin and a stable cropped template. This project has local unit tests for direction math, dynamic sizing, text-locator escaping, and result states. Real Android and iOS device coverage still needs to be run against the apps and driver versions you support.

## Release to Maven Central

Releases are made from **Actions → Release to GitHub & Maven Central → Run workflow**. Select a branch and enter a new semantic version without the `v` prefix (for example `1.1.0`). The workflow updates `pom.xml`, builds the artifacts, commits the version change to that branch, signs and uploads the Maven bundle, and creates the matching GitHub release and `v...` tag. A published version and tag cannot be reused.

Configure these repository Actions secrets before running the release:

- `GPG_PRIVATE_KEY`
- `GPG_PASSPHRASE`
- `MAVEN_CENTRAL_USERNAME`
- `MAVEN_CENTRAL_TOKEN`

The workflow requires permission to push a commit and create a release in the selected branch. Maven Central publication continues asynchronously after the bundle is accepted.

## License

MIT. See [LICENSE](LICENSE).
