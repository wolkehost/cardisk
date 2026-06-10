package io.wolke.cardisk.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Maps the outgoing XML response sent back to the USSD gateway.
 *
 * <pre>{@code
 * <!-- Session continues -->
 * <ussd>
 *   <type>2</type>
 *   <msg>Main Menu\n1. Balance\n2. Transfer</msg>
 * </ussd>
 *
 * <!-- Session ends -->
 * <ussd>
 *   <type>3</type>
 *   <msg>Your balance is $150.00</msg>
 * </ussd>
 * }</pre>
 */
@XmlRootElement(name = "ussd")
@XmlAccessorType(XmlAccessType.FIELD)
public class UssdResponse {

    /** 2 = session continues, 3 = session ends */
    @XmlElement(name = "type")
    public int type;

    /** Text to display on the handset */
    @XmlElement(name = "msg")
    public String msg;

    public UssdResponse() {}

    private UssdResponse(int type, String msg) {
        this.type = type;
        this.msg  = msg;
    }

    /** Session continues — user can type another input. */
    public static UssdResponse cont(String msg) {
        return new UssdResponse(2, msg);
    }

    /** Session ends — handset shows final message. */
    public static UssdResponse end(String msg) {
        return new UssdResponse(3, msg);
    }
}
