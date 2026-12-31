package com.trustshield.application;
import org.springframework.stereotype.Component; import java.util.*;
@Component public class RiskEngine {
 public RiskResult evaluate(OnboardingRequest r,long priorDeviceApplications){int score=0;List<String> rules=new ArrayList<>();if(!r.identityMatch()){score+=45;rules.add("IDENTITY_MISMATCH");}if(r.verificationFailures()>=2){score+=Math.min(30,r.verificationFailures()*10);rules.add("REPEATED_VERIFICATION_FAILURES");}if(!r.emailVerified()){score+=10;rules.add("EMAIL_UNVERIFIED");}if(!r.phoneVerified()){score+=10;rules.add("PHONE_UNVERIFIED");}if(priorDeviceApplications>=2){score+=25;rules.add("SHARED_DEVICE_PATTERN");}String cat=score>=60?"HIGH":score>=30?"MEDIUM":"LOW";String decision=!r.identityMatch()?"MANUAL_REVIEW":score>=75?"MANUAL_REVIEW":score>=40?"ADDITIONAL_VERIFICATION_REQUIRED":"VERIFIED";return new RiskResult(Math.min(score,100),cat,List.copyOf(rules),decision);}
}
