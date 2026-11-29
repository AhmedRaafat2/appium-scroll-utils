package io.github.ahmedraafat2.appiumscrollutils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScrollLocatorsTest {
    @Test
    void createsXPathLiteralsForTextWithoutQuotes() {
        assertEquals("'Continue'", ScrollLocators.xpathLiteral("Continue"));
    }

    @Test
    void escapesTextContainingBothQuoteTypes() {
        assertEquals("concat('it',\"'\",'s \"ok\"',\"'\",'')",
                ScrollLocators.xpathLiteral("it's \"ok\"'"));
    }
}
