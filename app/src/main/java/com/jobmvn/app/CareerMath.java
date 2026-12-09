package com.jobmvn.app;
import java.math.BigDecimal;
import java.math.RoundingMode;
public final class CareerMath {
 private CareerMath() {}
 private static BigDecimal amount(String raw) {
  if(raw==null||raw.trim().isEmpty())return BigDecimal.ZERO;
  String s=raw.trim(); if(!s.matches("[0-9]{1,8}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Enter a non-negative number (max 2 decimals).");
  return new BigDecimal(s);
 }
 public static BigDecimal[] estimate(String base,String hours,String rate,String allowance,String deduction) {
  BigDecimal b=amount(base),h=amount(hours),r=amount(rate),a=amount(allowance),d=amount(deduction);
  if(h.compareTo(BigDecimal.valueOf(744))>0)throw new IllegalArgumentException("OT hours cannot exceed 744 in a month.");
  BigDecimal ot=h.multiply(r).setScale(2,RoundingMode.HALF_UP),gross=b.add(ot).add(a).setScale(2,RoundingMode.HALF_UP);
  if(d.compareTo(gross)>0)throw new IllegalArgumentException("Deduction exceeds gross salary.");
  return new BigDecimal[]{ot,gross,gross.subtract(d).setScale(2,RoundingMode.HALF_UP)};
 }
}
