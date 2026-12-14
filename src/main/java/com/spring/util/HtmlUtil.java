package com.spring.util;

import java.net.URI;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * Shared input validation/sanitisation helpers. Stored rich text is cleaned
 * with an explicit allow-list so the database never contains script tags.
 */
public final class HtmlUtil {

    private static final Safelist RICH_TEXT = Safelist.relaxed()
            .addTags("u", "s", "p", "div", "br", "span", "ul", "ol", "li",
                    "b", "strong", "i", "em", "blockquote", "pre", "code")
            .addAttributes("a", "href", "title", "target", "rel")
            .addProtocols("a", "href", "http", "https", "mailto");

    private static final Safelist PLAIN = Safelist.none();

    private HtmlUtil() {
    }

    /** Sanitise rich text and enforce a plain-text length limit. */
    public static String sanitizeRichText(String html, int maxPlainLength) {
        if (html == null) {
            return null;
        }
        String clean = Jsoup.clean(html, RICH_TEXT);
        String text = Jsoup.parse(clean).text().trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > maxPlainLength) {
            throw new IllegalArgumentException("Text is too long");
        }
        return clean;
    }

    /**
     * Strip every HTML tag so the value is safe when rendered as plain text.
     * Note: the JSP that displays stored comments still uses {@code <c:out>},
     * which escapes the remaining text a second time.
     */
    public static String escape(String value) {
        if (value == null) {
            return null;
        }
        return Jsoup.clean(value, PLAIN);
    }

    /** Validate an absolute http(s) link and return it (or null). */
    public static String validateHttpLink(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String link = value.trim();
        if (link.length() > 500) {
            throw new IllegalArgumentException("Link is too long");
        }
        URI uri;
        try {
            uri = URI.create(link);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid link URL");
        }
        String scheme = uri.getScheme();
        if (scheme == null
                || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {
            throw new IllegalArgumentException("Invalid link URL");
        }
        return link;
    }
}
