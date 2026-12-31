package com.trustshield.application;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class RiskEngineTest {
 private final RiskEngine engine=new RiskEngine();
 @Test void cleanVerifiedApplicantGetsLowRisk(){var r=new OnboardingRequest("Ada Example","ada@example.test","+15550000000","1 Example Way","device-a",true,true,true,0);var result=engine.evaluate(r,0);assertEquals(0,result.score());assertEquals("LOW",result.category());assertEquals("VERIFIED",result.decision());}
 @Test void identityMismatchRoutesForManualReview(){var r=new OnboardingRequest("Ada Example","ada@example.test","+15550000000","1 Example Way","device-a",true,true,false,0);var result=engine.evaluate(r,0);assertTrue(result.rules().contains("IDENTITY_MISMATCH"));assertEquals("MANUAL_REVIEW",result.decision());}
 @Test void repeatedFailuresAndSharedDeviceIncreaseRisk(){var r=new OnboardingRequest("Ada Example","ada@example.test","+15550000000","1 Example Way","device-a",false,false,true,3);var result=engine.evaluate(r,2);assertEquals(75,result.score());assertEquals("HIGH",result.category());assertEquals("MANUAL_REVIEW",result.decision());}
}
