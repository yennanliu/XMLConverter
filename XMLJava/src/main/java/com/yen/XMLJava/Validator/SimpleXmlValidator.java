package com.yen.XMLJava.Validator;

import java.util.ArrayDeque;
import java.util.Deque;

public class SimpleXmlValidator {

    public static boolean determineXml(String xml) {
        if (xml == null || xml.isEmpty()) {
            return true;
        }

        Deque<String> stack = new ArrayDeque<>();
        int i = 0;

        while (i < xml.length()) {
            if (xml.charAt(i) != '<') {
                i++;
                continue;
            }

            int closeIndex = xml.indexOf('>', i + 1);
            if (closeIndex == -1) {
                return false;
            }

            String tagContent = xml.substring(i + 1, closeIndex);
            if (tagContent.isEmpty()) {
                return false;
            }

            if (!processTag(tagContent, stack)) {
                return false;
            }

            i = closeIndex + 1;
        }

        return stack.isEmpty();
    }

    /**
     * Processes a single tag content (the string between < and >).
     * Returns false if the tag is invalid (closing tag doesn't match stack top).
     */
    private static boolean processTag(String tagContent, Deque<String> stack) {
        if (tagContent.charAt(0) == '/') {
            String closingName = tagContent.substring(1);
            return !stack.isEmpty() && stack.pop().equals(closingName);
        }
        stack.push(tagContent);
        return true;
    }
}
