package com.gallery.commn.utils;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageUtil {
    private static final Pattern PATTERN = Pattern.compile("\\{([a-zA-Z][a-zA-Z0-9_]*)\\}");

    public static String replaceMessage(String template, Map<String, ?> params) {
        if(template == null) {
            return null;
        }

        if(params == null) {
            return template;
        }

        Matcher matcher = PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1);
            Object value = params.get(key);

            String replacement = value == null ? matcher.group(0) : String.valueOf(value);

            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(result);

        return result.toString();
    }
}
