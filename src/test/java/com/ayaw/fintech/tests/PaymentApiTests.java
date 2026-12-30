package com.ayaw.fintech.tests;

import com.ayaw.fintech.config.PaymentApiTestBase;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Contract-oriented positive and negative tests for a fictional payment API. */
public class PaymentApiTests extends PaymentApiTestBase {

    @Test(description = "A valid card payment is authorized and returns a transaction identifier")
    public void shouldAuthorizeValidPayment() {
        stubSuccessfulPayment();
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + VALID_TOKEN)
            .header("Idempotency-Key", "portfolio-order-1001")
            .body("{\"amount\":12500,\"currency\":\"EGP\",\"payment_method\":\"card\",\"order_id\":\"order-1001\"}")
        .when().post("/v1/payments")
        .then().statusCode(201).contentType(ContentType.JSON)
            .body("id", equalTo("pay_test_1001"))
            .body("status", equalTo("authorized"))
            .body("amount", equalTo(12500))
            .body("currency", equalTo("EGP"));
    }

    @Test(description = "Requests without a bearer token are rejected")
    public void shouldRejectUnauthenticatedRequest() {
        mockServer.stubFor(post(urlEqualTo("/v1/payments"))
            .willReturn(aResponse().withStatus(401).withHeader("Content-Type", "application/json")
                .withBody("{\"code\":\"UNAUTHORIZED\",\"message\":\"Bearer token is required\"}")));
        given().contentType(ContentType.JSON)
            .body("{\"amount\":12500,\"currency\":\"EGP\",\"payment_method\":\"card\"}")
        .when().post("/v1/payments")
        .then().statusCode(401).body("code", equalTo("UNAUTHORIZED"));
    }

    @Test(description = "An invalid amount is rejected with a stable validation error")
    public void shouldRejectZeroAmount() {
        mockServer.stubFor(post(urlEqualTo("/v1/payments"))
            .withHeader("Authorization", equalTo("Bearer " + VALID_TOKEN))
            .willReturn(aResponse().withStatus(422).withHeader("Content-Type", "application/json")
                .withBody("{\"code\":\"INVALID_AMOUNT\",\"field\":\"amount\",\"message\":\"Amount must be greater than zero\"}")));
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + VALID_TOKEN)
            .body("{\"amount\":0,\"currency\":\"EGP\",\"payment_method\":\"card\"}")
        .when().post("/v1/payments")
        .then().statusCode(422).body("code", equalTo("INVALID_AMOUNT"))
            .body("field", equalTo("amount"));
    }

    @Test(description = "An unsupported currency is rejected")
    public void shouldRejectUnsupportedCurrency() {
        mockServer.stubFor(post(urlEqualTo("/v1/payments"))
            .withHeader("Authorization", equalTo("Bearer " + VALID_TOKEN))
            .willReturn(aResponse().withStatus(422).withHeader("Content-Type", "application/json")
                .withBody("{\"code\":\"UNSUPPORTED_CURRENCY\",\"field\":\"currency\"}")));
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + VALID_TOKEN)
            .body("{\"amount\":12500,\"currency\":\"XYZ\",\"payment_method\":\"card\"}")
        .when().post("/v1/payments")
        .then().statusCode(422).body("code", equalTo("UNSUPPORTED_CURRENCY"));
    }

    @Test(description = "A refund request returns a pending refund resource")
    public void shouldCreateRefund() {
        mockServer.stubFor(post(urlEqualTo("/v1/payments/pay_test_1001/refunds"))
            .withHeader("Authorization", equalTo("Bearer " + VALID_TOKEN))
            .willReturn(aResponse().withStatus(202).withHeader("Content-Type", "application/json")
                .withBody("{\"refund_id\":\"ref_test_2001\",\"payment_id\":\"pay_test_1001\",\"status\":\"pending\",\"amount\":5000}")));
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + VALID_TOKEN)
            .body("{\"amount\":5000,\"reason\":\"customer_request\"}")
        .when().post("/v1/payments/pay_test_1001/refunds")
        .then().statusCode(202).body("refund_id", equalTo("ref_test_2001"))
            .body("status", equalTo("pending")).body("amount", equalTo(5000));
    }

    @Test(description = "The idempotency key is forwarded to protect against duplicate submissions")
    public void shouldSendIdempotencyKey() {
        stubSuccessfulPayment();
        given().contentType(ContentType.JSON).header("Authorization", "Bearer " + VALID_TOKEN)
            .header("Idempotency-Key", "same-request-key-001")
            .body("{\"amount\":12500,\"currency\":\"EGP\",\"payment_method\":\"card\"}")
        .when().post("/v1/payments")
        .then().statusCode(201);
        mockServer.verify(postRequestedFor(urlEqualTo("/v1/payments"))
            .withHeader("Idempotency-Key", equalTo("same-request-key-001")));
    }
}
