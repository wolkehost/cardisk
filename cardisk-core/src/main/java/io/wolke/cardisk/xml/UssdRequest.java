package io.wolke.cardisk.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Maps the incoming XML request from the USSD gateway.
 *
 * <pre>{@code
 * <ussd>
 *   <type>1</type>                   <!-- 1=new session, 2=continue -->
 *   <msisdn>258840000001</msisdn>
 *   <sessionid>abc-123</sessionid>
 *   <msg></msg>                      <!-- user input; empty on first request -->
 * </ussd>
 * }</pre>
 */
@XmlRootElement(name = "ussd")
@XmlAccessorType(XmlAccessType.FIELD)
public class UssdRequest {

    /** 1 = new session, 2 = continuation */
    @XmlElement(name = "type")
    public int type;

    /** Subscriber phone number */
    @XmlElement(name = "msisdn")
    public String msisdn;

    /** Unique session identifier from the gateway */
    @XmlElement(name = "sessionid")
    public String sessionId;

    /** Text typed by the user; empty string on first request */
    @XmlElement(name = "msg")
    public String msg = "";

    public UssdRequest() {}
}
