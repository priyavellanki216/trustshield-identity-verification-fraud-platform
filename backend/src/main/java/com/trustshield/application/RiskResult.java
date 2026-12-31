package com.trustshield.application;
import java.util.List;
public record RiskResult(int score,String category,List<String> rules,String decision) {}
