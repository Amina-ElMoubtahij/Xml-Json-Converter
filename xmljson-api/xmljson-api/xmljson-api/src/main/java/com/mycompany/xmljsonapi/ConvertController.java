/*
package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // XML → JSON
    // =====================
    @PostMapping(
            value = "/xmltojson",
            consumes = "application/xml",
            produces = "application/json"
    )
    public String xmlToJson(@RequestBody String xmlContent) throws Exception {
        JsonNode node = xmlMapper.readTree(xmlContent);
        return jsonMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(node);
    }

    // =====================
    // JSON → XML
    // =====================
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {
        JsonNode node = jsonMapper.readTree(jsonContent);
        return xmlMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(node);
    }
}
*/


/*

package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // XML → JSON
    // =====================
    @PostMapping(
            value = "/xmltojson",
            consumes = "application/xml",
            produces = "application/json"
    )
    public String xmlToJson(@RequestBody String xmlContent) throws Exception {
        JsonNode root = xmlMapper.readTree(xmlContent);
        normalizeXmlText(root);
        return jsonMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(root);
    }

    // =====================
    // JSON → XML
    // =====================
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {
        JsonNode root = jsonMapper.readTree(jsonContent);
        String xml = xmlMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(root);
        return restoreAttributesAndText(xml);
    }

    // =====================
    // NORMALIZE XML TEXT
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
    // RESTORE ATTRIBUTES & TEXT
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

/*
package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // XML → JSON
    // =====================
    @PostMapping(
            value = "/xmltojson",
            consumes = "application/xml",
            produces = "application/json"
    )
    public String xmlToJson(@RequestBody String xmlContent) throws Exception {

        // Lire le XML en Document pour récupérer le nom de la racine
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        String rootName = doc.getDocumentElement().getNodeName();

        // Convertir XML entier en JsonNode via Jackson
        JsonNode rootNode = xmlMapper.readTree(xmlContent);

        // Créer ObjectNode avec le vrai nom de racine
        ObjectNode wrapper = jsonMapper.createObjectNode();
        wrapper.set(rootName, rootNode);

        return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(wrapper);
    }

    // =====================
    // JSON → XML
    // =====================
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {

        JsonNode rootNode = jsonMapper.readTree(jsonContent);

        // Il doit y avoir exactement une racine
        if (!rootNode.isObject() || rootNode.size() != 1) {
            throw new Exception("Le JSON doit contenir exactement une racine.");
        }

        String rootName = rootNode.fieldNames().next();
        JsonNode rootContent = rootNode.get(rootName);

        ObjectNode wrapper = xmlMapper.createObjectNode();
        wrapper.set(rootName, rootContent);

        return xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(wrapper);
    }
}


/*


package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

import java.util.Iterator;
import java.util.Map;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // JSON → XML avec attributs
    // =====================
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {

        JsonNode rootNode = jsonMapper.readTree(jsonContent);

        if (!rootNode.isObject() || rootNode.size() != 1) {
            throw new Exception("Le JSON doit contenir exactement une racine.");
        }

        String rootName = rootNode.fieldNames().next();
        JsonNode rootContent = rootNode.get(rootName);

        // Convertir JSON en XML avec gestion des attributs
        String xml = buildXml(rootName, rootContent);

        return xml;
    }

    // =====================
    // Méthode récursive pour construire XML
    // =====================
    private String buildXml(String tag, JsonNode node) {

        StringBuilder sb = new StringBuilder();

        // Commencer tag
        sb.append("<").append(tag);

        // Si c'est un objet
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;

            // Attributs = tous les champs simples (textes) sans enfants
            Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
            StringBuilder childXml = new StringBuilder();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String key = entry.getKey();
                JsonNode value = entry.getValue();

                if (value.isValueNode()) {
                    // Transformer en attribut
                    sb.append(" ").append(key).append("=\"").append(value.asText()).append("\"");
                } else if (value.isArray()) {
                    for (JsonNode item : value) {
                        childXml.append(buildXml(key, item));
                    }
                } else {
                    childXml.append(buildXml(key, value));
                }
            }

            if (childXml.length() > 0) {
                sb.append(">");
                sb.append(childXml);
                sb.append("</").append(tag).append(">");
            } else {
                sb.append("/>");
            }

        } else if (node.isArray()) {
            for (JsonNode item : node) {
                sb.append(buildXml(tag, item));
            }
        } else {
            // Texte simple
            sb.append(">").append(node.asText()).append("</").append(tag).append(">");
        }

        return sb.toString();
    }
}
*/


/*
package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

    // =====================
    // XML → JSON
    // =====================
    @PostMapping(
            value = "/xmltojson",
            consumes = "application/xml",
            produces = "application/json"
    )
    public String xmlToJson(@RequestBody String xmlContent) throws Exception {

        // Lire le nom réel de la racine
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(
                new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8))
        );
        String rootName = doc.getDocumentElement().getNodeName();

        // Convertir XML → JsonNode
        JsonNode rootNode = xmlMapper.readTree(xmlContent);

        // Normaliser le texte XML ("" → value)
        normalizeXmlText(rootNode);

        // Envelopper avec la vraie racine
        ObjectNode wrapper = jsonMapper.createObjectNode();
        wrapper.set(rootName, rootNode);

        return jsonMapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(wrapper);
    }

    // =====================
    // JSON → XML
    // =====================
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {

        JsonNode rootNode = jsonMapper.readTree(jsonContent);

        if (!rootNode.isObject() || rootNode.size() != 1) {
            throw new Exception("Le JSON doit contenir exactement une seule racine.");
        }

        String rootName = rootNode.fieldNames().next();
        JsonNode rootContent = rootNode.get(rootName);

        ObjectNode wrapper = xmlMapper.createObjectNode();
        wrapper.set(rootName, rootContent);

        String xml = xmlMapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(wrapper);

        // Restaurer attributs + texte
        return restoreAttributesAndText(xml);
    }

    // =====================
    // NORMALISATION TEXTE XML
    // =====================
    private void normalizeXmlText(JsonNode node) {
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;

            // Texte XML → "value"
            if (obj.has("")) {
                JsonNode textNode = obj.get("");
                if (!textNode.asText().trim().isEmpty()) {
                    obj.set("value", textNode);
                }
                obj.remove("");
            }

            Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
            while (fields.hasNext()) {
                normalizeXmlText(fields.next().getValue());
            }
        } else if (node.isArray()) {
            for (JsonNode n : node) {
                normalizeXmlText(n);
            }
        }
    }

    // =====================
    // RESTAURATION ATTRIBUTS & TEXTE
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

            StringBuilder attrs = new StringBuilder();
            Matcher attrMatcher = Pattern
                    .compile("<(\\w+)>([^<]*)</\\1>")
                    .matcher(inner);

            while (attrMatcher.find()) {
                String name = attrMatcher.group(1);
                String value = attrMatcher.group(2).trim();

                if (!"value".equals(name) && !value.isEmpty()) {
                    attrs.append(" ")
                         .append(name)
                         .append("=\"")
                         .append(value)
                         .append("\"");
                }
            }

            matcher.appendReplacement(
                    sb,
                    "<" + tag + attrs + ">" + textValue + "</" + tag + ">"
            );
        }

        matcher.appendTail(sb);

        // Récursif pour imbrications
        return pattern.matcher(sb.toString()).find()
                ? restoreAttributesAndText(sb.toString())
                : sb.toString();
    }
}
*/

package com.mycompany.xmljsonapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.web.bind.annotation.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {

    private final XmlMapper xmlMapper = new XmlMapper();
    private final ObjectMapper jsonMapper = new ObjectMapper();

 
    @PostMapping(
        value = "/xmltojson",
        consumes = "application/xml",
        produces = "application/json"
)
public String xmlToJson(@RequestBody String xmlContent) throws Exception {

    xmlContent = cleanXml(xmlContent);
    
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    DocumentBuilder builder = factory.newDocumentBuilder();
    Document doc = builder.parse(
            new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8))
    );
    String rootName = doc.getDocumentElement().getNodeName();
    JsonNode rootNode = xmlMapper.readTree(xmlContent);
    normalizeXmlText(rootNode);

    
    ObjectNode wrapper = jsonMapper.createObjectNode();
    wrapper.set(rootName, rootNode);

    return jsonMapper
            .writerWithDefaultPrettyPrinter()
            .writeValueAsString(wrapper);
}

    
    @PostMapping(
            value = "/jsontoxml",
            consumes = "application/json",
            produces = "application/xml"
    )
    public String jsonToXml(@RequestBody String jsonContent) throws Exception {

        JsonNode rootNode = jsonMapper.readTree(jsonContent);

        if (!rootNode.isObject() || rootNode.size() != 1) {
            throw new Exception("Le JSON doit contenir exactement une seule racine.");
        }

        String rootName = rootNode.fieldNames().next();
        JsonNode rootContent = rootNode.get(rootName);

       
        String xml = xmlMapper
                .writerWithDefaultPrettyPrinter()
                .withRootName(rootName)
                .writeValueAsString(rootContent);

        
        return restoreAttributesAndText(xml);
    }

  
    private void normalizeXmlText(JsonNode node) {
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;

            if (obj.has("")) {
                JsonNode textNode = obj.get("");
                if (!textNode.asText().trim().isEmpty()) {
                    obj.set("value", textNode);
                }
                obj.remove("");
            }

            Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
            while (fields.hasNext()) {
                normalizeXmlText(fields.next().getValue());
            }
        } else if (node.isArray()) {
            for (JsonNode n : node) {
                normalizeXmlText(n);
            }
        }
    }

   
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

            StringBuilder attrs = new StringBuilder();
            Matcher attrMatcher = Pattern
                    .compile("<(\\w+)>([^<]*)</\\1>")
                    .matcher(inner);

            while (attrMatcher.find()) {
                String name = attrMatcher.group(1);
                String value = attrMatcher.group(2).trim();

                if (!"value".equals(name) && !value.isEmpty()) {
                    attrs.append(" ")
                         .append(name)
                         .append("=\"")
                         .append(value)
                         .append("\"");
                }
            }

            matcher.appendReplacement(
                    sb,
                    "<" + tag + attrs + ">" + textValue + "</" + tag + ">"
            );
        }

        matcher.appendTail(sb);

       
        return pattern.matcher(sb.toString()).find()
                ? restoreAttributesAndText(sb.toString())
                : sb.toString();
    }
    
   
private String cleanXml(String xml) {
    if (xml == null) return "";
   
    return xml.replaceAll("<\\?xml version=\"1\\.0\" encoding=\"\\s*[^\"?]+\"\\?>", "<?xml version=\"1.0\"?>");
}

    
    
}
