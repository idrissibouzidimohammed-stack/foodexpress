package ma.ensam.foodexpress.payment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight JAX-WS SOAP HTTP client calling {@code payment-provider-soap} (RM-03).
 */
@Component
public class SoapPaymentClient {
    private static final Pattern APPROVED_PATTERN = Pattern.compile("<approved>(true|false)</approved>");
    private static final Pattern REF_PATTERN = Pattern.compile("<providerReference>([^<]+)</providerReference>");
    private static final Pattern MSG_PATTERN = Pattern.compile("<message>([^<]+)</message>");

    private final String soapUrl;
    private final HttpClient httpClient;

    public SoapPaymentClient(@Value("${payment.soap.url:http://payment-provider-soap:8088/ws/payment}") String soapUrl) {
        this.soapUrl = soapUrl;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    }

    public record SoapAuthResult(boolean approved, String reference, String message) {}

    public SoapAuthResult authorize(Long orderId, String cardToken, String cardLast4, BigDecimal amount, String idempotencyKey) {
        String envelope = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pay="http://payment.foodexpress.ensam.ma/">
                  <soapenv:Header/>
                  <soapenv:Body>
                    <pay:authorizePayment>
                      <request>
                        <orderId>%d</orderId>
                        <cardToken>%s</cardToken>
                        <cardLast4>%s</cardLast4>
                        <amount>%s</amount>
                        <currency>MAD</currency>
                        <idempotencyKey>%s</idempotencyKey>
                      </request>
                    </pay:authorizePayment>
                  </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(orderId, safe(cardToken), safe(cardLast4), amount.toPlainString(), safe(idempotencyKey));
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(soapUrl))
                    .header("Content-Type", "text/xml; charset=UTF-8")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(envelope))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 500) {
                throw new IllegalStateException("SOAP Provider HTTP " + response.statusCode());
            }
            String body = response.body();
            boolean approved = extract(APPROVED_PATTERN, body).map(Boolean::parseBoolean).orElse(false);
            String ref = extract(REF_PATTERN, body).orElse(null);
            String msg = extract(MSG_PATTERN, body).orElse("Processed");
            return new SoapAuthResult(approved, ref, msg);
        } catch (Exception ex) {
            throw new IllegalStateException("SOAP payment provider unreachable: " + ex.getMessage(), ex);
        }
    }

    private java.util.Optional<String> extract(Pattern p, String text) {
        Matcher m = p.matcher(text);
        return m.find() ? java.util.Optional.of(m.group(1)) : java.util.Optional.empty();
    }

    private String safe(String s) {
        return s == null ? "" : s.replaceAll("[<>&\"']", "");
    }
}
