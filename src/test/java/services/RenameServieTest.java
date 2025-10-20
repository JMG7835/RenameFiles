package services;

import org.jmg.services.RenameService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RenameServieTest {

    public static final String IMAGES_TEMPS = "";

    private Path tempDir;
    private RenameService renameService;

    private final List<String> testFiles = List.of(
            "images/abc-pic.txt",
            "images/abc-pict-abc.JPEG",
            "images/abc-picture.JPG",
            "images/photo-abc.jpg",
            "images/pict.jpeg"
    );

    @BeforeAll
    void setup() throws IOException, URISyntaxException {

        renameService = new RenameService();
        ClassLoader classLoader = getClass().getClassLoader();
        tempDir = Files.createTempDirectory("temps");

        for (String resourcePath : testFiles) {
            try (InputStream is = classLoader.getResourceAsStream(resourcePath)) {
                if (is == null) throw new RuntimeException("Resource not found: " + resourcePath);
                Path targetPath = tempDir.resolve(Paths.get(resourcePath).getFileName());
                Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    @AfterAll
    void cleanup() throws IOException {
        // Nettoie le dossier temporaire
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(java.io.File::delete);
    }

    @Test
    void testRename() throws IOException {
        renameService.start(tempDir.toString(), "abc", "");

        assertTrue(Files.exists(tempDir.resolve("pict.JPEG")), "File pict.JPEG should exist");
        assertTrue(Files.exists(tempDir.resolve("picture.JPG")), "File picture.JPG should exist");
        assertTrue(Files.exists(tempDir.resolve("photo.jpg")), "File photo.jpg should exist");
        assertTrue(Files.exists(tempDir.resolve("pict.jpeg")), "File pict.jpeg should exist");
        assertTrue(Files.exists(tempDir.resolve("abc-pic.txt")), "File abc-pic.txt should exist");

        assertFalse(Files.exists(tempDir.resolve("abc-pict-abc.JPEG")), "File abc-pict-abc.JPEG should not exist");
        assertFalse(Files.exists(tempDir.resolve("abc-picture.JPG")), "File abc-picture.JPG should not exist");
        assertFalse(Files.exists(tempDir.resolve("photo-abc.jpg")), "File photo-abc.jpg should not exist");
    }

}
