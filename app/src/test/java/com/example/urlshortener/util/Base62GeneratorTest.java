package com.example.urlshortener.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Base62GeneratorTest {

    @Test
    void shouldGenerateCodeOfCorrectLength() {
        String code = Base62Generator.generateCode();
        assertEquals(6, code.length());
    }

    @Test
    void shouldGenerateDifferentCodes() {
        String code1 = Base62Generator.generateCode();
        String code2 = Base62Generator.generateCode();
        assertNotEquals(code1, code2);
    }
}
