package com.remotiex.clinicos.service.ex.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CsvExTest {

    private static String csv(Object... cells) {
        return new String(new CsvEx().row(cells).toBytes(), StandardCharsets.UTF_8);
    }

    @Test
    void startsWithTheMarkThatMakesExcelReadArabic() {
        assertThat(new CsvEx().row("كشف").toBytes()).startsWith(0xEF, 0xBB, 0xBF);
        assertThat(csv("كشف", null, 5)).isEqualTo("\uFEFFكشف,,5\r\n");
    }

    @Test
    void quotesTextThatWouldBreakARow() {
        assertThat(csv("a,b", "say \"hi\"", "two\nlines", "a;b")).isEqualTo("\uFEFF\"a,b\",\"say \"\"hi\"\"\",\"two\nlines\",\"a;b\"\r\n");
    }

    @ParameterizedTest
    @ValueSource(strings = { "=1+1", "+1", "-1", "@SUM(A1)", " =1+1", "＝1+1" })
    void textNeverRunsAsAFormula(String typed) {
        assertThat(csv(typed)).isEqualTo("\uFEFF'" + typed + "\r\n");
    }

    @Test
    void aTabOrNewLineInFrontDoesNotHideAFormula() {
        assertThat(csv("\t=1+1")).isEqualTo("\uFEFF\"'\t=1+1\"\r\n");
        assertThat(csv("\n=1+1")).isEqualTo("\uFEFF\"'\n=1+1\"\r\n");
    }

    @Test
    void amountsStayNumbers() {
        assertThat(csv(new BigDecimal("-50.00"), new BigDecimal("1E+3"))).isEqualTo("\uFEFF-50.00,1000\r\n");
    }

    @Test
    void phonesKeepTheirZero() {
        assertThat(CsvEx.phone("201055500903")).isEqualTo("0105 550 0903");
        assertThat(CsvEx.phone("12345")).isEqualTo("12345");
        assertThat(CsvEx.phone(null)).isNull();
    }
}
