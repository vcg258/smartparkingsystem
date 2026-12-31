package com.example.parkingsystem.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HtmlUtilTest {

    @Test
    @DisplayName("HTML 특수문자를 모두 치환한다")
    void escapesSpecialCharacters() {
        assertEquals("&lt;a b=&quot;1&quot; c=&#39;2&#39;&gt;&amp;", HtmlUtil.escape("<a b=\"1\" c='2'>&"));
    }

    @Test
    @DisplayName("null이면 빈 문자열을 반환한다")
    void returnsEmptyForNull() {
        assertEquals("", HtmlUtil.escape(null));
    }
}
