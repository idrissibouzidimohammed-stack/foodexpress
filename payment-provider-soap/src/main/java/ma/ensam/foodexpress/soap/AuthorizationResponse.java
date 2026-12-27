package ma.ensam.foodexpress.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AuthorizationResponse")
public class AuthorizationResponse {
    private boolean approved;
    private String providerReference;
    private String statusCode;
    private String message;

    public AuthorizationResponse() {
    }

    public AuthorizationResponse(boolean approved, String providerReference, String statusCode, String message) {
        this.approved = approved;
        this.providerReference = providerReference;
        this.statusCode = statusCode;
        this.message = message;
    }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }
    public String getStatusCode() { return statusCode; }
    public void setStatusCode(String statusCode) { this.statusCode = statusCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
