package com.arokytska.catalog.parser;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class FileNameParser {
    private static final Pattern FILE_NAME_PATTERN = Pattern.compile(
            "^products_(?<partnerId>[A-Z-]+)_(?<date>\\d{4}-\\d{2}-\\d{2})\\.csv$",
            Pattern.CASE_INSENSITIVE);


    public FileNameMetadata parse(String filename) {
        Matcher matcher = FILE_NAME_PATTERN.matcher(filename);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "File name %s does not match products_{partnerId}_{date}.csv".formatted(filename));
        }
        try {
            LocalDate exportDate = LocalDate.parse(matcher.group("date"));
            String partnerId = matcher.group("partnerId");
            return new FileNameMetadata(partnerId, exportDate);
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "File name %s does not have a valid date".formatted(filename));
        }
    }
}
