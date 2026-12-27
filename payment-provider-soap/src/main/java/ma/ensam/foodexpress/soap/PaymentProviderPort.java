package ma.ensam.foodexpress.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.math.BigDecimal;

@WebService(
        name = "PaymentProviderPortType",
        targetNamespace = "http://payment.foodexpress.ensam.ma/"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public interface PaymentProviderPort {

    @WebMethod(operationName = "authorizePayment")
    @WebResult(name = "authorizationResponse")
    AuthorizationResponse authorizePayment(@WebParam(name = "request") AuthorizationRequest request);

    @WebMethod(operationName = "refundPayment")
    @WebResult(name = "refundResponse")
    AuthorizationResponse refundPayment(
            @WebParam(name = "providerReference") String providerReference,
            @WebParam(name = "amount") BigDecimal amount,
            @WebParam(name = "reason") String reason
    );

    @WebMethod(operationName = "ping")
    @WebResult(name = "status")
    String ping();
}
