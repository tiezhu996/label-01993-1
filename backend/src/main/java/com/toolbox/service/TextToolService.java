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

    public Map<String, Object> regexTest(String pattern, String text, String flags) {
        if (pattern == null || pattern.isEmpty()) {
            throw new BusinessException("正则表达式不能为空");
        }
        if (text == null) {
            text = "";
        }
        log.info("Regex test: patternLen={}, textLen={}, flags={}", pattern.length(), text.length(), flags);

        int flagBits = 0;
        boolean global = false;
        if (flags != null) {
            for (char c : flags.toCharArray()) {
                switch (c) {
                    case 'g': global = true; break;
                    case 'i': flagBits |= Pattern.CASE_INSENSITIVE; break;
                    case 'm': flagBits |= Pattern.MULTILINE; break;
                    case 's': flagBits |= Pattern.DOTALL; break;
                    case 'u': flagBits |= Pattern.UNICODE_CASE; break;
                    case 'x': flagBits |= Pattern.COMMENTS; break;
                    default: break;
                }
            }
        }

        Pattern compiled;
        try {
            compiled = Pattern.compile(pattern, flagBits);
        } catch (PatternSyntaxException e) {
            throw new BusinessException("正则表达式语法错误：" + e.getDescription());
        }

        Matcher matcher = compiled.matcher(text);
        List<Map<String, Object>> matches = new ArrayList<>();
        int safetyLimit = 10000;
        while (matcher.find()) {
            Map<String, Object> match = new HashMap<>();
            match.put("match", matcher.group());
            match.put("start", matcher.start());
            match.put("end", matcher.end());
            int groupCount = matcher.groupCount();
            List<Map<String, Object>> groups = new ArrayList<>();
            for (int i = 1; i <= groupCount; i++) {
                Map<String, Object> g = new HashMap<>();
                g.put("index", i);
                g.put("value", matcher.group(i));
                int gs = -1;
                int ge = -1;
                try {
                    gs = matcher.start(i);
                    ge = matcher.end(i);
                } catch (Exception ignore) {
                    // group did not match
                }
                g.put("start", gs);
                g.put("end", ge);
                groups.add(g);
            }
            match.put("groups", groups);
            matches.add(match);
            if (!global) break;
            if (matches.size() >= safetyLimit) break;
            // avoid infinite loop on zero-width matches
            if (matcher.start() == matcher.end()) {
                if (matcher.end() >= text.length()) break;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("matched", !matches.isEmpty());
        result.put("count", matches.size());
        result.put("matches", matches);
        return result;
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
