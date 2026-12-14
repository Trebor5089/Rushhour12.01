package hu.nye.progtech;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MainTest {

    @Test
    void mainMetodusLefutHibaNelkul() {
        InputStream eredetiIn = System.in;
        try {
            ByteArrayInputStream bemenet = new ByteArrayInputStream(
                    "6\n".getBytes(StandardCharsets.UTF_8)
            );
            System.setIn(bemenet);

            assertDoesNotThrow(() -> Main.main(new String[]{}));
        } finally {
            System.setIn(eredetiIn);
        }
    }
}