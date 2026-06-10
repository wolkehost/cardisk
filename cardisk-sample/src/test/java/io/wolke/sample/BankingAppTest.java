package io.wolke.sample;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class BankingAppTest {

    private static final String MSISDN   = "258840000001";
    private static final String ENDPOINT = "/ussd";

    private String xml(int type, String sessionId, String msg) {
        return String.format("""
            <ussd>
                <type>%d</type>
                <msisdn>%s</msisdn>
                <sessionid>%s</sessionid>
                <msg>%s</msg>
            </ussd>
            """, type, MSISDN, sessionId, msg != null ? msg : "");
    }

    private io.restassured.response.Response post(String body) {
        return given()
            .contentType(ContentType.XML)
            .accept(ContentType.XML)
            .body(body)
            .when()
            .post(ENDPOINT);
    }

    @Test
    void shouldShowMainMenu_onNewSession() {
        post(xml(1, "s-menu-1", ""))
            .then()
            .statusCode(200)
            .body(containsString("Wolke Banking"))
            .body(containsString("Check Balance"))
            .body(containsString("Transfer Money"))
            .body(containsString("<type>2</type>"));
    }

    @Test
    void shouldShowBalance_whenOption1Selected() {
        String sid = "s-balance-1";
        post(xml(1, sid, ""));
        post(xml(2, sid, "1"))
            .then()
            .statusCode(200)
            .body(containsString("Balance"))
            .body(containsString("1500"))
            .body(containsString("<type>3</type>"));
    }

    @Test
    void shouldCompleteTransferFlow() {
        String sid = "s-transfer-1";
        post(xml(1, sid, ""));
        post(xml(2, sid, "2")).then().body(containsString("recipient"));
        post(xml(2, sid, "258840000002")).then().body(containsString("amount"));
        post(xml(2, sid, "200"))
            .then()
            .body(containsString("Transfer successful"))
            .body(containsString("258840000002"))
            .body(containsString("<type>3</type>"));
    }

    @Test
    void shouldShowSavingsSubMenu() {
        String sid = "s-savings-1";
        post(xml(1, sid, ""));
        post(xml(2, sid, "3"))
            .then()
            .body(containsString("Savings Account"))
            .body(containsString("Check Savings Balance"))
            .body(containsString("<type>2</type>"));
    }

    @Test
    void shouldHandleInvalidAmount_onTransfer() {
        String sid = "s-invalid-1";
        post(xml(1, sid, ""));
        post(xml(2, sid, "2"));
        post(xml(2, sid, "258840000002"));
        post(xml(2, sid, "not-a-number"))
            .then()
            .body(containsString("Invalid amount"))
            .body(containsString("<type>3</type>"));
    }

    @Test
    void shouldShowAbout_whenOption4Selected() {
        String sid = "s-about-1";
        post(xml(1, sid, ""));
        post(xml(2, sid, "4"))
            .then()
            .body(containsString("Cardisk"))
            .body(containsString("<type>3</type>"));
    }
}
