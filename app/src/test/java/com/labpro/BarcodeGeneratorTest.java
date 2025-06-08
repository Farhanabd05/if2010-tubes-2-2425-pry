// file: com.labpro.util.BarcodeGeneratorTest.java
package com.labpro;

import org.junit.jupiter.api.Test;
import java.io.File;
import com.labpro.util.BarcodeGenerator;
import static org.junit.jupiter.api.Assertions.*;

class BarcodeGeneratorTest {

    @Test
    void testGenerateCode128BarcodeImage() throws Exception {
        String text = "Elektronik";
        String tmpDir = System.getProperty("user.dir");
        String outputPath = tmpDir + File.separator + "test_electronic.png";

        // Hapus bila sebelumnya ada
        new File(outputPath).delete();

        BarcodeGenerator.generateCode128BarcodeImage(text, outputPath);

        File outFile = new File(outputPath);
        assertTrue(outFile.exists(), "File PNG harus dibuat di " + outputPath);
        assertTrue(outFile.length() > 0, "File tidak boleh kosong");

        // cleanup
        outFile.delete();
    }
}
