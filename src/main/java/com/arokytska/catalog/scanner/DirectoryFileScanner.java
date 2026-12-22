package com.arokytska.catalog.scanner;

import com.arokytska.catalog.parser.FileFormat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DirectoryFileScanner implements FileScanner {

    public static final String GLOB = Arrays.stream(FileFormat.values())
            .map(FileFormat::extension)
            .collect(Collectors.joining(",","*.{","}"));

    @Override
    public List<Path> scan(Path directory) throws IOException {
        List<Path> result = new ArrayList<>();
        try(DirectoryStream<Path> paths =Files.newDirectoryStream(directory, GLOB)) {
            for (Path entry: paths) {
                if(Files.isRegularFile(entry)) {
                    result.add(entry);
                }
            }
        }

        result.sort(Comparator.naturalOrder());
        log.debug("Found {} file(s) is {}",result.size(), directory);
        return result;


    }
}
