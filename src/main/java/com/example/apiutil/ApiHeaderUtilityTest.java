package com.example.apiutil;

import java.util.HashSet;
import java.util.Set;

public class ApiHeaderUtilityTest {
    public static void main(String[] args) {
        // Example API endpoint (returns headers)
        String apiUrl = "https://httpbin.org/headers";

        // Example: expected headers (replace with your own or load from Excel/DB)
        Set<String> expectedHeaders = new HashSet<>();
        expectedHeaders.add("Content-Type");
        expectedHeaders.add("Server");
        expectedHeaders.add("Date");

        // Call the utility and print the result
        String result = ApiHeaderUtility.process(apiUrl, expectedHeaders);
        System.out.println("Result: " + result);
    }
}
