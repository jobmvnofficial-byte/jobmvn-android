package com.jobmvn.app;

import java.net.URI;
import java.util.Locale;

/** Navigation restrictions for the candidate UI, not a replacement for server-side authorization. */
public final class RoutePolicy {
    private RoutePolicy() {}
    public static boolean isSite(String value) {
        try {
            URI u = URI.create(value);
            return "https".equalsIgnoreCase(u.getScheme()) && u.getRawUserInfo() == null
                && (u.getPort() == -1 || u.getPort() == 443)
                && ("jobmvn.com".equalsIgnoreCase(u.getHost()) || "www.jobmvn.com".equalsIgnoreCase(u.getHost()));
        } catch (RuntimeException e) { return false; }
    }
    private static boolean rolePath(String p) {
        return p.matches("^/(admin|recruiter|employer|ai-training)(/.*)?$");
    }
    public static boolean isCandidate(String value) {
        if (!isSite(value)) return false;
        try {
            URI u = URI.create(value).normalize();
            String p = (u.getPath() == null ? "/" : u.getPath()).toLowerCase(Locale.ROOT);
            String raw = u.getRawPath() == null ? "" : u.getRawPath().toLowerCase(Locale.ROOT);
            if (raw.contains("%") || p.contains("\\") || p.contains("//") || p.contains("/../") || p.endsWith("/..") || rolePath(p)) return false;
            String q = u.getQuery();
            if (q != null && (p.equals("/login") || p.startsWith("/auth/"))) {
                for (String item : q.split("&")) if (item.toLowerCase(Locale.ROOT).matches("(?:next|role|redirect_to)=.*(?:admin|recruiter|employer|ai-training).*")) return false;
            }
            return p.equals("/") || p.equals("") || p.matches("^/(jobs|candidate|auth|international|login|register|security|settings|privacy|terms|refund|about|contact|gallery|account-deletion)(/.*)?$");
        } catch (RuntimeException e) { return false; }
    }
    public static boolean isProfileSharePage(String value) {
        if (!isCandidate(value)) return false;
        try { String p=URI.create(value).getPath(); return p.matches("^/(candidate|candidate/profile|candidate/settings|settings)/?$"); }
        catch (RuntimeException e) { return false; }
    }
    public static boolean isResumePage(String value) {
        if (!isCandidate(value)) return false;
        try { return "/jobs/resume-builder".equals(URI.create(value).getPath()); } catch(RuntimeException e) { return false; }
    }
    public static boolean isResumeBlob(String page,String value) {
        if (!isResumePage(page)||value==null||!value.startsWith("blob:"))return false;
        try {
            URI p=URI.create(page), b=URI.create(value.substring(5));
            return isSite(b.toString())&&p.getHost().equalsIgnoreCase(b.getHost())&&b.getRawQuery()==null&&b.getRawFragment()==null&&b.getPath().matches("/[0-9a-fA-F-]{36}");
        }catch(RuntimeException e){return false;}
    }
    public static String publicShareURL(String value) {
        if(!isCandidate(value))return "";
        try {String p=URI.create(value).getPath(); if(p==null||!(p.equals("/")||p.matches("^/jobs(?:/(?:[a-zA-Z0-9_-]+|fairs/[a-zA-Z0-9_-]+|blog/[a-zA-Z0-9_-]+))?/?$")))return "";return "https://jobmvn.com"+p;}catch(RuntimeException e){return "";}
    }
    public static boolean isGoogleAuth(String value) {
        try {
            URI u=URI.create(value); String host=u.getHost();
            return "https".equalsIgnoreCase(u.getScheme()) && ("accounts.google.com".equalsIgnoreCase(host)
                || (host != null && host.endsWith(".supabase.co") && u.getPath()!=null && u.getPath().startsWith("/auth/v1/authorize")));
        } catch(RuntimeException e) { return false; }
    }
}
