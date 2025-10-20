package org.jmg.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class RenameService {

    public static final String REGEX = "-";
    public static final String DOT = ".";
    private static final Logger log = LoggerFactory.getLogger(RenameService.class);

    public void start(final String repositoryPath, final String findWord, final String newdWord) {

        Path repository = Paths.get(repositoryPath);
        try (Stream<Path> files = Files.list(repository)) {
            files.filter(Files::isRegularFile)
                    .filter(getPathExtensionValidated())
                    .forEach(file -> {
                        Path newFile = repository.resolve(rename(file.getFileName().toString(), findWord, newdWord));

                        try {
                            Files.move(file, newFile, StandardCopyOption.REPLACE_EXISTING);
                            log.info("Renommé : {} → {}", file.getFileName(), newFile.getFileName());
                        } catch (IOException e) {
                            log.error("Erreur pour : {} → {}", file.getFileName(), newFile.getFileName());
                        }
                    });
            log.info("Renomage Terminer");
        } catch (Exception ex) {
            log.error("Erreur lors du renommage : {}", ex.getMessage());
        }

    }

    private String rename(String oldName, String findWord, String newdWord) {
        String[] file = oldName.split("\\" + DOT);
        if (file.length == 0) {
            return oldName;
        }
        String[] name = file[0].replace(findWord, newdWord).split(REGEX);
        StringBuilder newName = new StringBuilder();
        for (int i = 0; i < name.length; i++) {
            String part = name[i];
            if (!part.isBlank()) {
                newName.append(part);
                if (i < name.length - 1) {
                    newName.append(REGEX);
                }
            }
        }
        return newName + DOT + file[1];
    }

    private static Predicate<Path> getPathExtensionValidated() {
        return p -> p.toString().endsWith("JPG") || p.toString().endsWith("jpg") || p.toString().endsWith("JPEG") || p.toString().endsWith("jpeg");
    }


}
