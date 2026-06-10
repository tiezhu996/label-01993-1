package com.toolbox.service;

import com.toolbox.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Slf4j
@Service
public class TextToolService {

    public String convertCase(String text, String type) {
        if (text == null) {
            throw new BusinessException("文本内容不能为空");
        }
        if (type == null) {
            throw new BusinessException("转换类型不能为空");
        }
        log.info("Case convert: type={}, length={}", type, text.length());
        switch (type.toUpperCase()) {
            case "UPPER":
                return text.toUpperCase();
            case "LOWER":
                return text.toLowerCase();
            case "CAPITALIZE":
                return capitalizeWords(text);
            case "CAMEL":
                return toCamelCase(text);
            case "SNAKE":
                return toSnakeCase(text);
            case "KEBAB":
                return toKebabCase(text);
            case "SWAP":
                return swapCase(text);
            default:
                throw new BusinessException("不支持的转换类型：" + type);
        }
    }

    public String base64Process(String text, String action) {
        log.info("Base64 process: action={}", action);
        if ("ENCODE".equalsIgnoreCase(action)) {
            return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
        } else if ("DECODE".equalsIgnoreCase(action)) {
            try {
                byte[] decoded = Base64.getDecoder().decode(text);
                return new String(decoded, StandardCharsets.UTF_8);
            } catch (IllegalArgumentException e) {
                throw new BusinessException("无效的 Base64 字符串");
            }
        }
        throw new BusinessException("不支持的操作类型：" + action);
    }

    public String urlEncode(String text, String action) {
        log.info("URL encode process: action={}", action);
        try {
            if ("ENCODE".equalsIgnoreCase(action)) {
                return URLEncoder.encode(text, "UTF-8");
            } else if ("DECODE".equalsIgnoreCase(action)) {
                return URLDecoder.decode(text, "UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException("编码错误");
        }
        throw new BusinessException("不支持的操作类型：" + action);
    }

    public String hash(String text, String algorithm) {
        log.info("Hash process: algorithm={}", algorithm);
        try {
            String alg;
            switch (algorithm.toUpperCase()) {
                case "MD5": alg = "MD5"; break;
                case "SHA1": alg = "SHA-1"; break;
                case "SHA256": alg = "SHA-256"; break;
                case "SHA512": alg = "SHA-512"; break;
                default: throw new BusinessException("不支持的算法：" + algorithm);
            }
            MessageDigest md = MessageDigest.getInstance(alg);
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("算法不可用：" + algorithm);
        }
    }

    public Map<String, Object> regexMatch(String pattern, String flags, String text) {
        log.info("Regex match: pattern={}, flags={}, textLength={}", pattern, flags, text.length());
        try {
            int flagBits = 0;
            if (flags != null) {
                if (flags.contains("i")) flagBits |= Pattern.CASE_INSENSITIVE;
                if (flags.contains("m")) flagBits |= Pattern.MULTILINE;
                if (flags.contains("s")) flagBits |= Pattern.DOTALL;
            }

            Pattern p = Pattern.compile(pattern, flagBits);
            Matcher m = p.matcher(text);

            List<Map<String, Object>> matches = new ArrayList<>();
            boolean isGlobal = flags != null && flags.contains("g");

            if (isGlobal) {
                while (m.find()) {
                    matches.add(buildMatchMap(m));
                }
            } else {
                if (m.find()) {
                    matches.add(buildMatchMap(m));
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("totalMatches", matches.size());
            result.put("matches", matches);
            return result;
        } catch (PatternSyntaxException e) {
            throw new BusinessException("正则表达式语法错误：" + e.getMessage());
        }
    }

    private Map<String, Object> buildMatchMap(Matcher m) {
        Map<String, Object> matchMap = new HashMap<>();
        matchMap.put("match", m.group());
        matchMap.put("start", m.start());
        matchMap.put("end", m.end());

        List<Map<String, Object>> groups = new ArrayList<>();
        int groupCount = m.groupCount();
        for (int i = 1; i <= groupCount; i++) {
            Map<String, Object> groupMap = new HashMap<>();
            groupMap.put("index", i);
            groupMap.put("value", m.group(i));
            groupMap.put("start", m.start(i));
            groupMap.put("end", m.end(i));
            groups.add(groupMap);
        }
        matchMap.put("groups", groups);
        return matchMap;
    }

    private String capitalizeWords(String text) {
        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;
        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
                sb.append(c);
            } else if (capitalizeNext) {
                sb.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    private String toCamelCase(String text) {
        String[] words = text.split("[\\s_\\-]+");
        StringBuilder sb = new StringBuilder(words[0].toLowerCase());
        for (int i = 1; i < words.length; i++) {
            if (!words[i].isEmpty()) {
                sb.append(Character.toUpperCase(words[i].charAt(0)));
                sb.append(words[i].substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    private String toSnakeCase(String text) {
        return text.replaceAll("([a-z])([A-Z])", "$1_$2")
                .replaceAll("[\\s\\-]+", "_")
                .toLowerCase();
    }

    private String toKebabCase(String text) {
        return text.replaceAll("([a-z])([A-Z])", "$1-$2")
                .replaceAll("[\\s_]+", "-")
                .toLowerCase();
    }

    private String swapCase(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) {
                sb.append(Character.toLowerCase(c));
            } else if (Character.isLowerCase(c)) {
                sb.append(Character.toUpperCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
