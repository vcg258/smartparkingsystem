package com.example.parkingsystem.util;

public class HtmlUtil {

    private HtmlUtil() {
    }

    // HTML 본문과 속성값에 넣기 전에 특수문자를 치환 (XSS 방지)
    public static String escape(Object value) {
        if (value == null) {
            return "";
        }

        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
