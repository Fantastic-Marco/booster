package com.zjkj.booster.json.xss;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HtmlUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.zjkj.booster.common.annotation.XssDefense;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * 处理前端入参的字符串文本，携带XSS攻击
 *
 * @author zhongym
 */
@Slf4j
public class XssDefenseDeserializer extends JsonDeserializer<String> implements ContextualDeserializer {
    private XssDefense.Pattern pattern = XssDefense.Pattern.REPLACE;

    public XssDefenseDeserializer() {
    }

    public XssDefenseDeserializer(XssDefense.Pattern pattern) {
        this.pattern = pattern;
    }

    @Override
    public String deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        String text = jsonParser.getText();
        if (StrUtil.isBlank(text)) {
            return text;
        }
        try {
            return cleanText(text);
        } catch (Exception e) {
            log.error("[XssDeserializer处理异常],{}", text, e);
        }
        return jsonParser.getText();
    }

    private String cleanText(String text) {
        switch (pattern) {
            case REPLACE:
                text = XssCleanRuleUtils.clean(text);
                break;
            case ESCAPE:
                text = HtmlUtil.escape(text);
                break;
            default:
                break;
        }
        return text;
    }


    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty beanProperty) {
        if (beanProperty != null) {
            XssDefense annotation = beanProperty.getAnnotation(XssDefense.class);
            if (annotation != null) {
                return new XssDefenseDeserializer(annotation.pattern());
            }
        }
        return this;
    }


    private static class XssCleanRuleUtils {

        private final static Pattern[] scriptPatterns = {
                Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
                Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
                Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)
        };

        public static String clean(String value) {
            if (value == null) {
                return null;
            }
            value = value.replaceAll("\0|\n|\r", "");
            for (Pattern pattern : scriptPatterns) {
                value = pattern.matcher(value).replaceAll("");
            }
            return value.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
        }
    }

}
