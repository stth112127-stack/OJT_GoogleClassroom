package com.spring.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HtmlUtilTest {

    @Test
    void sanitizeRichTextRemovesScriptsAndEventHandlers() {
        String dirty = "<p onclick=\"steal()\">Hello <script>alert('x')</script>"
                + "<a href=\"javascript:alert(1)\">link</a><img src=x onerror=alert(1)></p>";
        String clean = HtmlUtil.sanitizeRichText(dirty, 200);
        assertTrue(clean.contains("Hello"), "plain text is preserved");
        assertTrue(clean.toLowerCase().contains("link"), "link text is preserved");
        assertTrue(!clean.toLowerCase().contains("script"), "script tag is removed");
        assertTrue(!clean.toLowerCase().contains("onclick"), "event handler is removed");
        assertTrue(!clean.toLowerCase().contains("onerror"), "image event handler is removed");
        assertTrue(!clean.toLowerCase().contains("javascript:"), "javascript URL is removed");
    }

    @Test
    void sanitizeRichTextKeepsAllowedFormattingAndSafeLinks() {
        String clean = HtmlUtil.sanitizeRichText(
                "<p><strong>Bold</strong> <a href=\"https://example.com\">ok</a></p>", 200);
        assertTrue(clean.contains("<strong>Bold</strong>"));
        assertTrue(clean.contains("href=\"https://example.com\""));
    }

    @Test
    void sanitizeRichTextRejectsOverlongText() {
        assertThrows(IllegalArgumentException.class,
                () -> HtmlUtil.sanitizeRichText("1234567890", 5));
    }

    @Test
    void sanitizeRichTextReturnsNullForBlankOrNull() {
        assertNull(HtmlUtil.sanitizeRichText(null, 10));
        assertNull(HtmlUtil.sanitizeRichText("<p>   </p>", 10));
    }

    @Test
    void escapeStripsMarkupSoNoTagsReachThePage() {
        // The stored value is rendered with <c:out>, which escapes again, so
        // removing the tags here is both safe and avoids double-escaping.
        // Jsoup also discards the body of script/style elements entirely.
        assertEquals("", HtmlUtil.escape("<script>alert(1)</script>"));
        assertEquals("bold", HtmlUtil.escape("<b>bold</b>"));
        assertEquals("", HtmlUtil.escape("<img src=x onerror=alert(1)>"));
        assertNull(HtmlUtil.escape(null));
    }

    @Test
    void validateHttpLinkAcceptsOnlyAbsoluteHttpAndHttps() {
        assertEquals("https://example.com/a?b=1",
                HtmlUtil.validateHttpLink("  https://example.com/a?b=1  "));
        assertEquals("http://example.com", HtmlUtil.validateHttpLink("http://example.com"));
        assertNull(HtmlUtil.validateHttpLink("   "));
        assertNull(HtmlUtil.validateHttpLink(null));
        assertThrows(IllegalArgumentException.class,
                () -> HtmlUtil.validateHttpLink("javascript:alert(1)"));
        assertThrows(IllegalArgumentException.class,
                () -> HtmlUtil.validateHttpLink("ftp://example.com/file"));
        assertThrows(IllegalArgumentException.class,
                () -> HtmlUtil.validateHttpLink("/relative/path"));
        assertThrows(IllegalArgumentException.class,
                () -> HtmlUtil.validateHttpLink("https://"));
    }

    @Test
    void validateHttpLinkRejectsOverlongLinks() {
        StringBuilder sb = new StringBuilder("https://example.com/");
        while (sb.length() <= 500) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        assertThrows(IllegalArgumentException.class, () -> HtmlUtil.validateHttpLink(tooLong));
    }
}
