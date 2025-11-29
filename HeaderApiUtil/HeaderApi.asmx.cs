using System;
using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using System.Net;
using System.Web;
using System.Web.Services;

namespace HeaderApiUtil
{
    [WebService(Namespace = "http://headerapiutil.example.com/")]
    [WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
    public class HeaderApi : WebService
    {
        // Reads API URL and SQL config from web.config
        private static string ApiUrl => ConfigurationManager.AppSettings["ApiUrl"];
        private static string SqlConnStr => ConfigurationManager.ConnectionStrings["HeaderDb"].ConnectionString;
        private static string SqlTable => ConfigurationManager.AppSettings["SqlTable"];
        private static string SqlColumn => ConfigurationManager.AppSettings["SqlColumn"];
        private static string ExcelPath => ConfigurationManager.AppSettings["ExcelPath"];
        private static string ExcelColumn => ConfigurationManager.AppSettings["ExcelColumn"];

        [WebMethod]
        public string CheckHeader(string key)
        {
            try
            {
                // 1. Call the external API with the key (e.g., as a query param)
                var apiHeaders = GetApiResponseHeaders(key);

                // 2. Get expected headers from SQL or Excel
                HashSet<string> expectedHeaders;
                if (!string.IsNullOrEmpty(SqlConnStr) && !string.IsNullOrEmpty(SqlTable) && !string.IsNullOrEmpty(SqlColumn))
                    expectedHeaders = GetExpectedHeadersFromSql();
                else if (!string.IsNullOrEmpty(ExcelPath) && !string.IsNullOrEmpty(ExcelColumn))
                    expectedHeaders = GetExpectedHeadersFromExcel();
                else
                    return "Configuration error: No data source specified.";

                // 3. Compare and return result
                return CompareHeaders(apiHeaders, expectedHeaders);
            }
            catch (Exception ex)
            {
                return "Error: " + ex.Message;
            }
        }

        private Dictionary<string, string> GetApiResponseHeaders(string key)
        {
            var headers = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
            var url = ApiUrl.Contains("{key}") ? ApiUrl.Replace("{key}", key) : ApiUrl + "?key=" + key;
            var request = (HttpWebRequest)WebRequest.Create(url);
            request.Method = "GET";
            using (var response = (HttpWebResponse)request.GetResponse())
            {
                foreach (string h in response.Headers)
                {
                    headers[h] = response.Headers[h];
                }
            }
            return headers;
        }

        private HashSet<string> GetExpectedHeadersFromSql()
        {
            var headers = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            using (var conn = new SqlConnection(SqlConnStr))
            using (var cmd = new SqlCommand($"SELECT [{SqlColumn}] FROM [{SqlTable}]", conn))
            {
                conn.Open();
                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        headers.Add(reader[0].ToString());
                    }
                }
            }
            return headers;
        }

        private HashSet<string> GetExpectedHeadersFromExcel()
        {
            // Excel reading not implemented for .NET 3.5 in this snippet.
            // You can use a library like ExcelDataReader or OLEDB for .xls files.
            throw new NotImplementedException("Excel reading not implemented in this example.");
        }

        private string CompareHeaders(Dictionary<string, string> apiHeaders, HashSet<string> expectedHeaders)
        {
            foreach (var expected in expectedHeaders)
            {
                if (!apiHeaders.ContainsKey(expected))
                    return "Header mismatch: Missing " + expected;
            }
            return "All headers matched.";
        }
    }
}
