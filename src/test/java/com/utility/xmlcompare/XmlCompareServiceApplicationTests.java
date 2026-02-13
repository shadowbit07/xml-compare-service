package com.utility.xmlcompare;

import com.utility.xmlcompare.service.ApiClientService;
import com.utility.xmlcompare.service.ComparisonResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class XmlCompareServiceApplicationTests {

    private MockRestServiceServer mockServer;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @org.junit.jupiter.api.BeforeEach
    public void init() {
        mockServer = MockRestServiceServer.bindTo(restTemplate).build();
        mockServer.reset();
    }

    @Test
    void testComparison() throws Exception {
        String xml1 = "<root><items><item><id>1</id><name>Item One</name></item><item><id>2</id><name>Item Two</name></item></items></root>";
        String xml2 = "<ns:root><ns:items><ns:item><ns:id>1</ns:id><ns:name>Item One Modified</ns:name></ns:item><ns:item><ns:id>3</ns:id><ns:name>Item Three</ns:name></ns:item></ns:items></ns:root>";

        // Read expected request bodies
        Resource request1 = new ClassPathResource("request1.xml");
        String requestBody1 = new String(request1.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        Resource request2 = new ClassPathResource("request2.xml");
        String requestBody2 = new String(request2.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        // API 1
        mockServer.expect(requestTo("http://localhost:8081/api/v1/documents"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Source-System", "Legacy"))
                .andExpect(content().string(requestBody1))
                .andRespond(withSuccess(xml1, MediaType.APPLICATION_XML));

        // API 2
        mockServer.expect(requestTo("http://localhost:8082/api/v1/documents"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Source-System", "Modern"))
                .andExpect(content().string(requestBody2))
                .andRespond(withSuccess(xml2, MediaType.APPLICATION_XML));

        ResponseEntity<ComparisonResult> response = testRestTemplate.getForEntity("/api/compare",
                ComparisonResult.class);

        if (response.getStatusCode().isError()) {
            System.out.println("Response Status: " + response.getStatusCode());
        }

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        ComparisonResult result = response.getBody();

        assertThat(result).isNotNull();
        assertThat(result.getDifferences()).hasSize(1);
        assertThat(result.getDifferences().get("1")).contains("Item One");
        assertThat(result.getMissingInApi2()).containsExactly("2");
        assertThat(result.getMissingInApi1()).containsExactly("3");

        mockServer.verify();
    }
}
