package com.utility.xmlcompare.service;

import com.utility.xmlcompare.config.ComparisonProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.diff.Diff;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

@Service
@RequiredArgsConstructor
@Slf4j
public class XmlComparisonService {

    private final ApiClientService apiClientService;
    private final ComparisonProperties properties;

    public ComparisonResult compare() {
        log.info("Starting comparison...");
        ComparisonResult result = new ComparisonResult();

        try {
            // 1. Fetch
            String xml1 = apiClientService.fetchXmlResponse(properties.getApi1());
            String xml2 = apiClientService.fetchXmlResponse(properties.getApi2());

            // 2. Preprocess (strip prefixes if configured)
            if (properties.getApi1().isIgnoreElementPrefix()) {
                xml1 = stripPrefixes(xml1);
            }
            if (properties.getApi2().isIgnoreElementPrefix()) {
                xml2 = stripPrefixes(xml2);
            }

            // 3. Parse and Map Documents
            Map<String, Node> docs1 = extractDocuments(xml1, properties.getDocument().getRootPath(),
                    properties.getApi1().getIdPath());
            Map<String, Node> docs2 = extractDocuments(xml2, properties.getDocument().getRootPath(),
                    properties.getApi2().getIdPath());

            // 4. Compare
            Set<String> allIds = new HashSet<>();
            allIds.addAll(docs1.keySet());
            allIds.addAll(docs2.keySet());

            for (String id : allIds) {
                boolean in1 = docs1.containsKey(id);
                boolean in2 = docs2.containsKey(id);

                if (in1 && !in2) {
                    result.getMissingInApi2().add(id);
                } else if (!in1 && in2) {
                    result.getMissingInApi1().add(id);
                } else {
                    // Compare content
                    Node node1 = docs1.get(id);
                    Node node2 = docs2.get(id);

                    // Convert nodes back to string for XMLUnit comparison (or compare text
                    // content/structure)
                    // Using XMLUnit's DiffBuilder on the Nodes directly is possible if we wrap them
                    // Or we can construct Source from Node

                    Diff diff = DiffBuilder.compare(node1)
                            .withTest(node2)
                            .ignoreWhitespace()
                            .checkForSimilar()
                            .build();

                    if (diff.hasDifferences()) {
                        result.getDifferences().put(id, diff.toString());
                    }
                }
            }

        } catch (Exception e) {
            log.error("Error during comparison", e);
            throw new RuntimeException("Comparison failed", e);
        }

        return result;
    }

    private String stripPrefixes(String xml) {
        // Regex to strip namespaces from open and close tags: <ns:Tag> -> <Tag>,
        // </ns:Tag> -> </Tag>
        // Use a reluctant quantifier for the prefix
        return xml.replaceAll("(<\\/?)(\\w+):(\\w+)", "$1$3");
    }

    private Map<String, Node> extractDocuments(String xml, String rootPath, String idPath) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new InputSource(new StringReader(xml)));

        XPath xpath = XPathFactory.newInstance().newXPath();
        NodeList nodes = (NodeList) xpath.evaluate(rootPath, doc, XPathConstants.NODESET);

        Map<String, Node> map = new HashMap<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            String id = (String) xpath.evaluate(idPath, node, XPathConstants.STRING);
            if (id != null && !id.isEmpty()) {
                map.put(id, node);
            } else {
                log.warn("Found document without ID using path: {}", idPath);
            }
        }
        return map;
    }
}
