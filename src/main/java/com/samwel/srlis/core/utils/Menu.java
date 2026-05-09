package com.samwel.srlis.core.utils;

import org.springframework.stereotype.Component;

@Component
public class Menu {

    /**
     * Check if the current URL exactly matches the menu URL
     */
    public static boolean isActive(String currentUri, String menuUri) {
        if (currentUri == null || menuUri == null) {
            return false;
        }
        return currentUri.equals(menuUri);
    }

    /**
     * Check if the current URL starts with a specific prefix
     * Useful for dropdown menus and sections
     */
    public static boolean isActiveStartsWith(String currentUri, String prefix) {
        if (currentUri == null || prefix == null) {
            return false;
        }
        return currentUri.startsWith(prefix);
    }

    /**
     * Check if the current URL contains a specific string
     */
    public static boolean isActiveContains(String currentUri, String text) {
        if (currentUri == null || text == null) {
            return false;
        }
        return currentUri.contains(text);
    }

    /**
     * Check if the current URL matches any of the provided URLs
     */
    public static boolean isAnyActive(String currentUri, String... urls) {
        if (currentUri == null || urls == null) {
            return false;
        }
        for (String url : urls) {
            if (currentUri.equals(url)) {
                return true;
            }
        }
        return false;
    }
}