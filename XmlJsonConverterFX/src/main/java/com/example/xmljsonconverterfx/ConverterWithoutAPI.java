 /*package com.example.xmljsonconverterfx;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConverterWithoutAPI {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // XML → JSON
    // =====================
    public String xmlToJson(String xmlContent) throws IOException {
        JsonNode root = xmlMapper.readTree(xmlContent);
        normalizeXmlText(root);
        return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
    }

    // =====================
    // JSON → XML
    // =====================
    public String jsonToXml(String jsonContent) throws IOException {
        JsonNode root = jsonMapper.readTree(jsonContent);
        String xml = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        return restoreAttributesAndText(xml);
    }

    // =====================
    // Remplace "" par "value" pour un JSON stable
    // =====================
    private void normalizeXmlText(JsonNode node) {
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            if (obj.has("")) {
                obj.set("value", obj.get("").asText().trim().isEmpty() ? null : obj.get(""));
                obj.remove("");
            }
            obj.fields().forEachRemaining(e -> normalizeXmlText(e.getValue()));
        } else if (node.isArray()) {
            for (JsonNode n : node) normalizeXmlText(n);
        }
    }

    // =====================
    // Restaure les attributs et le texte
    // Transforme :
    // <tag><attr>value</attr><value>text</value></tag>
    // en :
    // <tag attr="value">text</tag>
    // =====================
    private String restoreAttributesAndText(String xml) {
        Pattern pattern = Pattern.compile(
                "<(\\w+)>(\\s*(?:<\\w+>[^<]*</\\w+>\\s*)+)<value>([^<]*)</value>\\s*</\\1>",
                Pattern.DOTALL
        );

        Matcher matcher = pattern.matcher(xml);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String tag = matcher.group(1);
            String inner = matcher.group(2);
            String textValue = matcher.group(3).trim();

            // Extraire tous les enfants comme attributs sauf <value>
            String attrs = "";
            Matcher attrMatcher = Pattern.compile("<(\\w+)>([^<]*)</\\1>").matcher(inner);
            while (attrMatcher.find()) {
                String name = attrMatcher.group(1);
                String value = attrMatcher.group(2).trim();
                if (!name.equals("value") && !value.isEmpty()) {
                    attrs += " " + name + "=\"" + value + "\"";
                }
            }

            matcher.appendReplacement(sb, "<" + tag + attrs + ">" + textValue + "</" + tag + ">");
        }
        matcher.appendTail(sb);

        // Appliquer récursivement pour les tags imbriqués
        return pattern.matcher(sb.toString()).find() ? restoreAttributesAndText(sb.toString()) : sb.toString();
    }
}
*/

package com.example.xmljsonconverterfx;

import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;

public class ConverterWithoutAPI {

   
    public String xmlToJson(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setIgnoringComments(true);
        factory.setNamespaceAware(false);

        Document doc = factory.newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)));

        Element root = doc.getDocumentElement();

        Map<String, Object> json = new LinkedHashMap<>();
        json.put(root.getTagName(), elementToValue(root));

        return JsonWriter.pretty(json);
    }
    
    
    public String jsonToXml(String json) throws Exception {
        Object parsed = new JsonSimpleParser(json).parse();

        if (parsed instanceof Map<?, ?> map && map.size() == 1) {
            String rootName = map.keySet().iterator().next().toString();
            Object rootValue = map.values().iterator().next();
            return xmlFromParsed(rootName, rootValue);
        }

        return xmlFromParsed("root", parsed);
    }

    private Object elementToValue(Element element) {
        Map<String, Object> map = new LinkedHashMap<>();

        NamedNodeMap attrs = element.getAttributes();
        if (attrs != null && attrs.getLength() > 0) {
            Map<String, Object> attrMap = new LinkedHashMap<>();
            for (int i = 0; i < attrs.getLength(); i++) {
                Node a = attrs.item(i);
                attrMap.put(a.getNodeName(), a.getNodeValue());
            }
            map.put("@attributes", attrMap);
        }

        NodeList children = element.getChildNodes();
        boolean hasElementChild = false;

        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (n.getNodeType() == Node.ELEMENT_NODE) {
                hasElementChild = true;
                Element child = (Element) n;

                String tag = child.getTagName();
                Object value = elementToValue(child);

                if (map.containsKey(tag)) {
                    Object existing = map.get(tag);
                    if (existing instanceof List<?> list) {
                        @SuppressWarnings("unchecked")
                        List<Object> l = (List<Object>) list;
                        l.add(value);
                    } else {
                        List<Object> list = new ArrayList<>();
                        list.add(existing);
                        list.add(value);
                        map.put(tag, list);
                    }
                } else {
                    map.put(tag, value);
                }
            }
        }

        String directText = getDirectText(element).trim();

        if (!hasElementChild) {
            if (map.containsKey("@attributes")) {
                if (!directText.isEmpty()) map.put("#text", directText);
                return map;
            }
            return directText;
        }

        if (!directText.isEmpty()) {
            map.put("#text", directText);
        }

        return map;
    }

    private String getDirectText(Element element) {
        StringBuilder sb = new StringBuilder();
        NodeList children = element.getChildNodes();

        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (n.getNodeType() == Node.TEXT_NODE) {
                String t = n.getTextContent();
                if (t != null && !t.isBlank()) {
                    sb.append(t);
                }
            }
        }
        return sb.toString();
    }

  
    

    private String xmlFromParsed(String rootName, Object rootValue) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append(buildXml(rootName, rootValue, 0));
        return xml.toString();
    }

    private String buildXml(String name, Object value, int indent) {
        String pad = "  ".repeat(Math.max(0, indent));

        if (value == null) return pad + "<" + name + "/>\n";

        if (value instanceof List<?> list) {
            StringBuilder sb = new StringBuilder();
            for (Object item : list) {
                sb.append(buildXml(name, item, indent));
            }
            return sb.toString();
        }

        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return pad + "<" + name + ">" + escapeXml(String.valueOf(value)) + "</" + name + ">\n";
        }

        if (!(value instanceof Map<?, ?>)) {
            return pad + "<" + name + ">" + escapeXml(String.valueOf(value)) + "</" + name + ">\n";
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) value;

        StringBuilder attrs = new StringBuilder();
        Object attrObj = map.get("@attributes");
        if (attrObj instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> a = (Map<String, Object>) attrObj;
            for (var e : a.entrySet()) {
                attrs.append(" ")
                        .append(e.getKey())
                        .append("=\"")
                        .append(escapeXml(String.valueOf(e.getValue())))
                        .append("\"");
            }
        }

        Object textObj = map.get("#text");
        String text = (textObj == null) ? null : String.valueOf(textObj);
        if (text != null && text.trim().isEmpty()) text = null;

        List<String> childKeys = new ArrayList<>();
        for (String k : map.keySet()) {
            if (k.equals("@attributes") || k.equals("#text")) continue;
            childKeys.add(k);
        }

        if (childKeys.isEmpty()) {
            if (text == null || text.isBlank()) return pad + "<" + name + attrs + "/>\n";
            return pad + "<" + name + attrs + ">" + escapeXml(text) + "</" + name + ">\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(pad).append("<").append(name).append(attrs).append(">");
        if (text != null && !text.isBlank()) sb.append(escapeXml(text));
        sb.append("\n");

        for (String ck : childKeys) {
            Object cv = map.get(ck);
            if (cv instanceof List<?> list) {
                for (Object item : list) sb.append(buildXml(ck, item, indent + 1));
            } else {
                sb.append(buildXml(ck, cv, indent + 1));
            }
        }

        sb.append(pad).append("</").append(name).append(">\n");
        return sb.toString();
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    // =====================
    // JSON Writer
    // =====================
    private static class JsonWriter {
        static String pretty(Object v) {
            StringBuilder sb = new StringBuilder();
            write(v, sb, 0);
            sb.append("\n");
            return sb.toString();
        }

        private static void write(Object v, StringBuilder sb, int indent) {
            if (v == null) { sb.append("null"); return; }
            if (v instanceof String s) { sb.append("\"").append(escape(s)).append("\""); return; }
            if (v instanceof Number || v instanceof Boolean) { sb.append(v); return; }

            if (v instanceof List<?> list) {
                sb.append("[");
                if (!list.isEmpty()) sb.append("\n");
                for (int i = 0; i < list.size(); i++) {
                    sb.append("  ".repeat(indent + 1));
                    write(list.get(i), sb, indent + 1);
                    if (i < list.size() - 1) sb.append(",");
                    sb.append("\n");
                }
                if (!list.isEmpty()) sb.append("  ".repeat(indent));
                sb.append("]");
                return;
            }

            if (v instanceof Map<?, ?> mapAny) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) mapAny;
                sb.append("{");
                if (!map.isEmpty()) sb.append("\n");
                int k = 0;
                for (var e : map.entrySet()) {
                    sb.append("  ".repeat(indent + 1));
                    sb.append("\"").append(escape(e.getKey())).append("\": ");
                    write(e.getValue(), sb, indent + 1);
                    if (k < map.size() - 1) sb.append(",");
                    sb.append("\n");
                    k++;
                }
                if (!map.isEmpty()) sb.append("  ".repeat(indent));
                sb.append("}");
                return;
            }

            sb.append("\"").append(escape(String.valueOf(v))).append("\"");
        }

        private static String escape(String s) {
            return s.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
        }
    }
}
