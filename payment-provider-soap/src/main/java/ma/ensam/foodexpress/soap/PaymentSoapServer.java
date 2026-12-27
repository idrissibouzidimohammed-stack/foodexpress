package ma.ensam.foodexpress.soap;

import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

public class PaymentSoapServer {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentSoapServer.class);

    public static void main(String[] args) throws InterruptedException {
        String host = System.getenv().getOrDefault("SOAP_HOST", "0.0.0.0");
        String port = System.getenv().getOrDefault("SOAP_PORT", "8088");
        String url = "http://" + host + ":" + port + "/ws/payment";

        PaymentProviderServiceImpl service = new PaymentProviderServiceImpl();
        Endpoint endpoint = Endpoint.publish(url, service);
        LOG.info("SOAP Payment Provider started at {} (WSDL: {}?wsdl)", url, url);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Stopping SOAP Payment Provider...");
            endpoint.stop();
        }));
        new CountDownLatch(1).await();
    }
}
