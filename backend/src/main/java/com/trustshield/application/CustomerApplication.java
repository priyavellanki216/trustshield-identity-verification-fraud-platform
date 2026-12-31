package com.trustshield.application;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="customer_applications", indexes={@Index(name="idx_application_status",columnList="status"),@Index(name="idx_application_device",columnList="device_id")})
public class CustomerApplication {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false,length=120) private String fullName;
 @Column(nullable=false,length=200) private String email;
 @Column(nullable=false,length=32) private String phone;
 @Column(nullable=false,length=240) private String address;
 @Column(name="device_id",nullable=false,length=100) private String deviceId;
 @Column(nullable=false,length=40) private String status="RECEIVED";
 @Column(nullable=false) private boolean emailVerified;
 @Column(nullable=false) private boolean phoneVerified;
 @Column(nullable=false) private boolean identityMatch;
 @Column(nullable=false) private int verificationFailures;
 @Column(nullable=false) private int riskScore;
 @Column(nullable=false,length=40) private String riskCategory="LOW";
 @Column(length=1000) private String riskReasons="";
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected CustomerApplication() {}
 public CustomerApplication(String fullName,String email,String phone,String address,String deviceId,boolean emailVerified,boolean phoneVerified,boolean identityMatch,int verificationFailures){this.fullName=fullName;this.email=email;this.phone=phone;this.address=address;this.deviceId=deviceId;this.emailVerified=emailVerified;this.phoneVerified=phoneVerified;this.identityMatch=identityMatch;this.verificationFailures=verificationFailures;}
 public UUID getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getAddress(){return address;} public String getDeviceId(){return deviceId;} public String getStatus(){return status;} public boolean isEmailVerified(){return emailVerified;} public boolean isPhoneVerified(){return phoneVerified;} public boolean isIdentityMatch(){return identityMatch;} public int getVerificationFailures(){return verificationFailures;} public int getRiskScore(){return riskScore;} public String getRiskCategory(){return riskCategory;} public String getRiskReasons(){return riskReasons;} public Instant getCreatedAt(){return createdAt;}
 public void evaluate(int score,String category,String reasons,String decision){riskScore=score;riskCategory=category;riskReasons=reasons;status=decision;}
}
