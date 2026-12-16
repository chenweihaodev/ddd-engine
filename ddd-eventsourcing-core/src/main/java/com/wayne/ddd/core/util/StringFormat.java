package com.wayne.ddd.core.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringFormat {

    public final static String paramPrefixSign = "\\{";
    public final static String paramSuffixSign = "}";

    public static String format(String format, Map<String, String> params) {
        String result = format;
        for (Map.Entry<String, String> e : params.entrySet()) {
            result = result.replaceAll(paramPrefixSign + e.getKey() + paramSuffixSign, e.getValue());
        }
        return result;
    }

    public static Map<String, String> parse(String format, String value) {
        List<String> names = new ArrayList<>();
        Matcher m = Pattern.compile(paramPrefixSign + "(\\w+)" + paramSuffixSign).matcher(format);
        StringBuilder sb = new StringBuilder("^");
        int last = 0;
        while (m.find()) {
            sb.append(Pattern.quote(format.substring(last, m.start()))); // 字面量转义
            names.add(m.group(1));
            sb.append("(?<").append(m.group(1)).append(">(.+?))");
            last = m.end();
        }
        sb.append(Pattern.quote(format.substring(last))).append("$");

        Pattern p = Pattern.compile(sb.toString());
        Matcher matcher = p.matcher(value);
        Map<String, String> result = new LinkedHashMap<>();
        if (matcher.matches()) {
            for (String n : names) result.put(n, matcher.group(n));
        }
        return result;
    }

}
