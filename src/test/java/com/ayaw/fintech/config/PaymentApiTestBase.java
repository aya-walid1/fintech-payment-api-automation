package com.ayaw.fintech.config;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/** Starts an isolated mock payment service for a deterministic test run. */
public abstract class PaymentApiTestBase {
    protected static WireMockServer mockServer;
    protected static final String VALID_TOKEN = "test-token-not-a-real-credential";

    @BeforeClass(alwaysRun = true)
    public void startMockService() {
        mockServer = new WireMockServer(options().dynamicPort());
        mockServer.start();
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = mockServer.port();
    }

    @BeforeMethod(alwaysRun = true)
    public void resetStubs() {
        mockServer.resetAll();
    }

    protected void stubSuccessfulPayment() {
        mockServer.stubFor(post(urlEqualTo("/v1/payments"))
            .withHeader("Authorization", equalTo("Bearer " + VALID_TOKEN))
            .willReturn(aResponse().withStatus(201).withHeader("Content-Type", "application/json")
                .withBody("""
                    {"id":"pay_test_1001","status":"authorized","amount":12500,"currency":"EGP","payment_method":"card"}
                    """)));
    }

    @AfterClass(alwaysRun = true)
    public void stopMockService() {
        if (mockServer != null && mockServer.isRunning()) mockServer.stop();
        RestAssured.reset();
    }
}
