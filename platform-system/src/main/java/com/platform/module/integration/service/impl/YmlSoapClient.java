package com.platform.module.integration.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.Charset;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 云牧联 ERP Delphi IHyServer SOAP 客户端
 * <p>
 * 接口地址: http://192.168.3.128:8021/soap/IHyServer
 * WSDL:     http://192.168.3.128:8021/wsdl/IHyServer
 * <p>
 * FDData 格式 (ADBS binary, 通过逆向工程确认):
 * ┌──────────────────────────────────────────────────────────────────┐
 * │ HEADER: 'ADBS' (4 bytes)                                         │
 * │                                                                  │
 * │ SCHEMA SECTION (列定义):                                          │
 * │   第一列: FF 0C FF [0B or 0D] 04 00 [len 4B LE] [UTF-16LE name]  │
 * │   后续列: FE FF [0B or 0D]    04 00 [len 4B LE] [UTF-16LE name]  │
 * │   Schema 结束标志: FE FE FF                                       │
 * │                                                                  │
 * │ DATA SECTION (数据行):                                            │
 * │   行起始: FF [1F or 20 or 21] 00 00                               │
 * │   Col0值: [len 4B LE] [bytes]                                    │
 * │   Col1+值: [col_idx 2B LE] [len 4B LE] [bytes]   (1-based idx)  │
 * │   行结束: FE FE FF                                                │
 * │                                                                  │
 * │ 编码规则:                                                         │
 * │   - 若奇数位字节全为0x00 → UTF-16LE (ASCII/Latin BMP)            │
 * │   - 若奇数位字节在0x4E~0x9F(CJK) → UTF-16LE (中文)               │
 * │   - 否则 → GBK (中文SQL Server标准编码)                           │
 * └──────────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Component
public class YmlSoapClient {

    private static final String SOAP_NS = "urn:HyServerIntf-IHyServer";
    private static final Pattern FD_DATA_PATTERN =
            Pattern.compile("<FDData[^>]*>([^<]+)</FDData>", Pattern.DOTALL);
    private static final Pattern RETURN_PATTERN =
            Pattern.compile("<return[^>]*>(\\d+)</return>");
    private static final Pattern ERROR_PATTERN =
            Pattern.compile("<sErrorMsg[^>]*>([^<]{1,500})</sErrorMsg>");

    private static final Charset GBK = Charset.forName("GBK");
    private static final Charset UTF16LE = java.nio.charset.StandardCharsets.UTF_16LE;
    private static final Charset LATIN1 = java.nio.charset.StandardCharsets.ISO_8859_1;

    @Value("${yml.soap.url:http://192.168.3.128:8021/soap/IHyServer}")
    private String soapUrl;

    @Value("${yml.api.db-name:HY_DT}")
    private String defaultDbName;

    private final RestTemplate restTemplate = new RestTemplate();

    // ================================================================
    //  Public API
    // ================================================================

    /**
     * 执行 SELECT SQL，返回所有行（每行为字段名->值 Map）
     *
     * @param dbName SQLServer 数据库名
     * @param sql    SELECT 语句
     * @return 结果行列表
     */
    public List<Map<String, Object>> queryList(String dbName, String sql) {
        String resp = callGetDataFromServer(dbName, sql);
        if (resp == null) return Collections.emptyList();

        int rc = parseReturnCode(resp);
        if (rc != 0) {
            String err = parseErrorMsg(resp);
            log.warn("IHyServer queryList failed [db={}, sql={}] rc={} err={}", dbName, abbrev(sql, 100), rc, err);
            return Collections.emptyList();
        }

        byte[] fdData = extractFdData(resp);
        if (fdData == null || fdData.length == 0) return Collections.emptyList();

        return parseFdData(fdData);
    }

    /**
     * 使用默认数据库执行查询
     */
    public List<Map<String, Object>> queryList(String sql) {
        return queryList(defaultDbName, sql);
    }

    /**
     * 执行 DML 语句（INSERT/UPDATE/DELETE）
     *
     * @return true=成功
     */
    public boolean execute(String dbName, String sql) {
        String body = buildSoapEnvelope("UpdateFromServer",
                "<sDBname xsi:type=\"xsd:string\">" + escapeXml(dbName) + "</sDBname>\n" +
                "<SqlStr xsi:type=\"xsd:string\">" + escapeXml(sql) + "</SqlStr>\n" +
                "<sParam xsi:type=\"xsd:string\"></sParam>\n" +
                "<sErrorMsg xsi:type=\"xsd:string\"></sErrorMsg>",
                "UpdateFromServer");
        String resp = postSoap(body);
        if (resp == null) return false;
        int rc = parseReturnCode(resp);
        if (rc != 0) {
            log.warn("IHyServer execute failed rc={} err={}", rc, parseErrorMsg(resp));
        }
        return rc == 0;
    }

    /**
     * 获取默认数据库名
     */
    public String getDefaultDbName() {
        return defaultDbName;
    }

    // ================================================================
    //  SOAP call
    // ================================================================

    private String callGetDataFromServer(String dbName, String sql) {
        String params =
                "<sDBname xsi:type=\"xsd:string\">" + escapeXml(dbName) + "</sDBname>\n" +
                "<SqlStr xsi:type=\"xsd:string\">" + escapeXml(sql) + "</SqlStr>\n" +
                "<sParam xsi:type=\"xsd:string\"></sParam>\n" +
                "<FDData xsi:type=\"xsd:string\"></FDData>\n" +
                "<sErrorMsg xsi:type=\"xsd:string\"></sErrorMsg>";
        String body = buildSoapEnvelope("GetDataFromServer", params, "GetDataFromServer");
        return postSoap(body);
    }

    private String buildSoapEnvelope(String method, String params, String soapAction) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
               "<SOAP-ENV:Envelope\n" +
               "  xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\"\n" +
               "  xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"\n" +
               "  xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
               "  xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\"\n" +
               "  xmlns:NS=\"" + SOAP_NS + "\">\n" +
               "  <SOAP-ENV:Body SOAP-ENV:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\">\n" +
               "    <NS:" + method + ">\n" +
               params + "\n" +
               "    </NS:" + method + ">\n" +
               "  </SOAP-ENV:Body>\n" +
               "</SOAP-ENV:Envelope>";
    }

    private String postSoap(String body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "text/xml; charset=utf-8");
            // SOAPAction should be quoted
            headers.set("SOAPAction", "\"" + SOAP_NS + "#GetDataFromServer\"");
            HttpEntity<byte[]> entity = new HttpEntity<>(body.getBytes(java.nio.charset.StandardCharsets.UTF_8), headers);
            ResponseEntity<byte[]> response = restTemplate.exchange(soapUrl, HttpMethod.POST, entity, byte[].class);
            byte[] respBytes = response.getBody();
            if (respBytes == null) return null;
            return new String(respBytes, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("IHyServer SOAP call failed: {}", e.getMessage());
            return null;
        }
    }

    // ================================================================
    //  Response parsing
    // ================================================================

    private int parseReturnCode(String resp) {
        Matcher m = RETURN_PATTERN.matcher(resp);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    private String parseErrorMsg(String resp) {
        Matcher m = ERROR_PATTERN.matcher(resp);
        return m.find() ? m.group(1) : "";
    }

    private byte[] extractFdData(String resp) {
        Matcher m = FD_DATA_PATTERN.matcher(resp);
        if (!m.find()) return null;
        String b64 = m.group(1).replaceAll("[\r\n\\s]", "");
        try {
            return Base64.getDecoder().decode(b64);
        } catch (Exception e) {
            log.warn("FDData base64 decode failed: {}", e.getMessage());
            return null;
        }
    }

    // ================================================================
    //  FDData ADBS binary parser  (v2 - reverse-engineered format)
    // ================================================================

    /**
     * 解析 Delphi FireDAC ADBS 二进制数据为 Java List&lt;Map&gt;
     */
    public List<Map<String, Object>> parseFdData(byte[] data) {
        if (data == null || data.length < 8) return Collections.emptyList();

        // Verify ADBS magic
        if (data[0] != 'A' || data[1] != 'D' || data[2] != 'B' || data[3] != 'S') {
            log.warn("FDData does not start with ADBS magic");
            return Collections.emptyList();
        }

        List<String> columns = extractColumnNames(data);
        log.debug("ADBS column names ({}): {}", columns.size(), columns);

        List<List<String>> rows = extractRows(data);
        log.debug("ADBS rows: {}", rows.size());

        List<Map<String, Object>> result = new ArrayList<>();
        for (List<String> row : rows) {
            Map<String, Object> map = new LinkedHashMap<>();
            for (int i = 0; i < row.size(); i++) {
                String key = (i < columns.size()) ? columns.get(i) : "col" + i;
                map.put(key, row.get(i));
            }
            result.add(map);
        }
        return result;
    }

    /**
     * 从 ADBS schema 区提取列名 (UTF-16LE 编码)
     * <p>
     * 格式: FE FF [0B or 0D] 04 00 [len 4B LE] [UTF-16LE name bytes]
     * 第一列: FF 0C FF [0B or 0D] 04 00 [len 4B LE] [UTF-16LE name bytes]
     */
    private List<String> extractColumnNames(byte[] data) {
        // Schema ends at first FE FE FF
        int schemaEnd = indexOf(data, new byte[]{(byte)0xFE, (byte)0xFE, (byte)0xFF}, 0);
        if (schemaEnd < 0) schemaEnd = data.length / 2;

        List<String> columns = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int i = 4; // skip ADBS

        while (i < schemaEnd - 8) {
            // Pattern 1: FE FF [0B or 0D]  followed by  04 00 [len 4B] [UTF-16LE]
            if ((data[i] & 0xFF) == 0xFE && (data[i+1] & 0xFF) == 0xFF
                    && ((data[i+2] & 0xFF) == 0x0B || (data[i+2] & 0xFF) == 0x0D)) {
                int j = i + 3;
                String name = tryReadColName(data, j, schemaEnd);
                if (name != null && !seen.contains(name)) {
                    seen.add(name);
                    columns.add(name);
                }
                i += 3;
                continue;
            }

            // Pattern 2: FF 0C FF  followed by  [0B or 0D] 04 00 [len 4B] [UTF-16LE]
            if ((data[i] & 0xFF) == 0xFF && (data[i+1] & 0xFF) == 0x0C
                    && (data[i+2] & 0xFF) == 0xFF) {
                int j = i + 3;
                if (j < schemaEnd && ((data[j] & 0xFF) == 0x0B || (data[j] & 0xFF) == 0x0D)) {
                    j++;
                }
                String name = tryReadColName(data, j, schemaEnd);
                if (name != null && !seen.contains(name)) {
                    seen.add(name);
                    columns.add(name);
                }
                i += 3;
                continue;
            }

            i++;
        }
        return columns;
    }

    /** Try to read a column name at position j (expects 04 00 [len 4B LE] [UTF-16LE]) */
    private String tryReadColName(byte[] data, int j, int limit) {
        if (j + 6 >= limit) return null;
        if ((data[j] & 0xFF) != 0x04 || (data[j+1] & 0xFF) != 0x00) return null;
        int len = readInt32LE(data, j + 2);
        if (len < 2 || len > 256 || len % 2 != 0 || j + 6 + len > limit) return null;
        try {
            String name = new String(data, j + 6, len, UTF16LE).replace("\0", "");
            if (!name.isEmpty() && name.chars().allMatch(c -> c >= 32 || c == 9)) {
                return name;
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * 从 ADBS 数据区提取所有行
     * <p>
     * 行格式:
     *   FF [type 20/21/1F] 00 00  [col0: len 4B + bytes]
     *                             [colN: idx 2B + len 4B + bytes]  ...
     *   FE FE FF  (row end)
     */
    private List<List<String>> extractRows(byte[] data) {
        // Skip schema section
        int schemaEnd = indexOf(data, new byte[]{(byte)0xFE, (byte)0xFE, (byte)0xFF}, 0);
        if (schemaEnd < 0) return Collections.emptyList();
        int pos = schemaEnd + 3; // skip FE FE FF

        List<List<String>> rows = new ArrayList<>();
        int len = data.length;

        while (pos < len - 4) {
            // Row start: FF [20 or 21 or 1F] 00 00
            if ((data[pos] & 0xFF) == 0xFF
                    && ((data[pos+1] & 0xFF) == 0x20 || (data[pos+1] & 0xFF) == 0x21
                        || (data[pos+1] & 0xFF) == 0x1F)
                    && (data[pos+2] & 0xFF) == 0x00
                    && (data[pos+3] & 0xFF) == 0x00) {

                pos += 4; // skip FF type 00 00
                List<String> row = new ArrayList<>();

                // Col0: [len 4B LE] [bytes]
                if (pos + 4 <= len) {
                    int vlen = readInt32LE(data, pos);
                    if (vlen >= 0 && vlen <= 65536 && pos + 4 + vlen <= len) {
                        row.add(smartDecode(data, pos + 4, vlen));
                        pos += 4 + vlen;
                    } else {
                        pos++;
                        continue;
                    }
                }

                // Col1+: [col_idx 2B LE] [len 4B LE] [bytes]
                while (pos < len - 2) {
                    int b0 = data[pos] & 0xFF;
                    int b1 = (pos + 1 < len) ? (data[pos+1] & 0xFF) : 0xFF;

                    // Row end: FE FE FF
                    if (b0 == 0xFE && b1 == 0xFE) {
                        if (pos + 2 < len && (data[pos+2] & 0xFF) == 0xFF) {
                            pos += 3;
                        } else {
                            pos += 2;
                        }
                        break;
                    }

                    // col_idx: 2B LE, value 1-500, high byte = 0x00
                    int colIdx = b0 | (b1 << 8);
                    if (b1 == 0x00 && colIdx >= 1 && colIdx <= 500 && pos + 6 <= len) {
                        int vlen = readInt32LE(data, pos + 2);
                        if (vlen >= 0 && vlen <= 65536 && pos + 6 + vlen <= len) {
                            row.add(smartDecode(data, pos + 6, vlen));
                            pos += 6 + vlen;
                            continue;
                        }
                    }

                    pos++; // skip unknown byte
                }

                if (!row.isEmpty()) {
                    rows.add(row);
                }
                continue;
            }
            pos++;
        }
        return rows;
    }

    /**
     * 智能解码字段字节
     * <p>
     * 检测规则:
     * 1. 偶数字节长度 + 全部奇数位字节=0x00 → UTF-16LE (ASCII/Latin)
     * 2. 偶数字节长度 + 奇数位字节主要在 0x4E-0x9F → UTF-16LE (CJK中文)
     * 3. 否则 → GBK (SQL Server 中文版默认编码)
     * 4. GBK失败 → ISO-8859-1 兜底
     */
    private String smartDecode(byte[] data, int offset, int length) {
        if (length == 0) return "";

        if (length >= 2 && length % 2 == 0) {
            // Sample odd-position bytes (high bytes of potential UTF-16LE pairs)
            int pairs = length / 2;
            int sample = Math.min(pairs, 10);
            int zeroCount = 0;
            int cjkCount = 0;
            for (int k = 0; k < sample; k++) {
                int oddByte = data[offset + 2*k + 1] & 0xFF;
                if (oddByte == 0x00) zeroCount++;
                else if (oddByte >= 0x4E && oddByte <= 0x9F) cjkCount++;
            }

            // All odd bytes = 0x00 → UTF-16LE ASCII
            if (zeroCount == sample) {
                try {
                    String s = new String(data, offset, length, UTF16LE).replace("\0", "");
                    if (!s.isEmpty()) return s;
                } catch (Exception ignored) {}
            }

            // Majority odd bytes in CJK range → UTF-16LE Chinese
            if (cjkCount >= sample * 0.5 && sample >= 2) {
                try {
                    String s = new String(data, offset, length, UTF16LE).replace("\0", "");
                    if (!s.isEmpty() && s.chars().allMatch(c -> c >= 32 || c == 9 || c == 10 || c == 13)) {
                        return s;
                    }
                } catch (Exception ignored) {}
            }
        }

        // GBK fallback
        try {
            String s = new String(data, offset, length, GBK).replace("\0", "");
            if (!s.isEmpty()) return s;
        } catch (Exception ignored) {}

        // Latin-1 last resort
        return new String(data, offset, length, LATIN1).replace("\0", "");
    }

    // ================================================================
    //  Utilities
    // ================================================================

    /** Read 32-bit little-endian int from byte array */
    private static int readInt32LE(byte[] data, int offset) {
        return (data[offset] & 0xFF)
             | ((data[offset+1] & 0xFF) << 8)
             | ((data[offset+2] & 0xFF) << 16)
             | ((data[offset+3] & 0xFF) << 24);
    }

    /** Find first occurrence of pattern in data starting at fromIndex */
    private static int indexOf(byte[] data, byte[] pattern, int fromIndex) {
        outer:
        for (int i = fromIndex; i <= data.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
                if (data[i+j] != pattern[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private String abbrev(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
