
// --- CONFIGURATION EXAMPLES ---
// To use Excel as source for expected headers:
// Set<String> expectedHeaders = ApiHeaderUtility.getExpectedHeadersFromExcel(
//     "src/main/resources/headers.xlsx", // Path to Excel file
//     0,                                 // Sheet index (0 = first sheet)
//     0                                  // Column index (0 = first column)
// );

// To use MySQL table as source for expected headers:
// Set<String> expectedHeaders = ApiHeaderUtility.getExpectedHeadersFromMySQL(
//     "jdbc:mysql://localhost:3306/your_db", // DB URL
//     "username",                            // DB user
//     "password",                            // DB password
//     "table_name",                          // Table name
//     "column_name"                           // Column with header names
// );

package com.example.apiutil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@SuppressWarnings("unused")
public class ApiHeaderUtility {
    // Make HTTP GET request and return headers
    @SuppressWarnings("deprecation")
    public static Map<String, String> getApiResponseHeaders(String apiUrl) throws Exception {
        Map<String, String> headers = new HashMap<>();
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();
            for (Map.Entry<String, java.util.List<String>> entry : conn.getHeaderFields().entrySet()) {
                if (entry.getKey() != null && !entry.getValue().isEmpty()) {
                    headers.put(entry.getKey(), entry.getValue().get(0));
                }
            }
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("cors")) {
                throw new Exception("CORS error: " + e.getMessage());
            } else {
                throw new Exception("HTTP error: " + e.getMessage());
            }
        }
        return headers;
    }

    // To use MySQL table as source for expected headers:
    // Set<String> expectedHeaders = ApiHeaderUtility.getExpectedHeadersFromMySQL(
    //     "jdbc:mysql://localhost:3306/your_db", // DB URL
    //     "username",                            // DB user
    //     "password",                            // DB password
    //     "table_name",                          // Table name
    //     "column_name"                           // Column with header names
    // );
    // Read expected headers from MySQL table
    public static Set<String> getExpectedHeadersFromMySQL(String url, String user, String pass, String table, String column) throws Exception {
        Set<String> headers = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT " + column + " FROM " + table)) {
            while (rs.next()) {
                headers.add(rs.getString(1));
            }
        } catch (Exception e) {
            throw new Exception("DB error: " + e.getMessage());
        }
        return headers;
    }

    // To use Excel as source for expected headers:
    // Set<String> expectedHeaders = ApiHeaderUtility.getExpectedHeadersFromExcel(
    //     "src/main/resources/headers.xlsx", // Path to Excel file
    //     0,                                 // Sheet index (0 = first sheet)
    //     0                                  // Column index (0 = first column)
    // );
    // Read expected headers from Excel (XLSX)
    public static Set<String> getExpectedHeadersFromExcel(String filePath, int sheetIndex, int columnIndex) throws Exception {
        Set<String> headers = new HashSet<>();
        try (FileInputStream fis = new FileInputStream(new File(filePath));
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFSheet sheet = workbook.getSheetAt(sheetIndex);
            for (Row row : sheet) {
                Cell cell = row.getCell(columnIndex);
                if (cell != null) {
                    headers.add(cell.toString().trim());
                }
            }
        } catch (Exception e) {
            throw new Exception("Excel error: " + e.getMessage());
        }
        return headers;
    }

    // Compare headers and return result
    public static String compareHeaders(Map<String, String> apiHeaders, Set<String> expectedHeaders) {
        for (String expected : expectedHeaders) {
            if (!apiHeaders.containsKey(expected)) {
                return "Header mismatch: Missing " + expected;
            }
        }
        return "All headers matched.";
    }

    // Main utility method
    public static String process(String apiUrl, Set<String> expectedHeaders) {
        try {
            Map<String, String> apiHeaders = getApiResponseHeaders(apiUrl);
            return compareHeaders(apiHeaders, expectedHeaders);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
