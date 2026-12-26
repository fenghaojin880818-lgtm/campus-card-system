package com.sau.campuscard.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Servlet 层通用小工具：参数解析、金额校验、Flash 提示。 */
public final class WebUtil {
    private WebUtil() {}
    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
    public static Long longParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        if (v.isEmpty()) return null;
        try { return Long.parseLong(v); } catch (NumberFormatException e) { return null; }
    }
    /** 解析大于 0 的金额，统一保留两位小数；非法时抛 IllegalArgumentException（中文提示）。 */
    public static BigDecimal moneyParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        if (v.isEmpty()) throw new IllegalArgumentException("请输入金额");
        BigDecimal amount;
        try { amount = new BigDecimal(v); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("金额格式不正确，请输入数字"); }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("金额必须大于 0");
        if (amount.scale() > 2) throw new IllegalArgumentException("金额最多保留两位小数");
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
    public static LocalDate dateParam(HttpServletRequest req, String name, LocalDate fallback) {
        String v = param(req, name);
        if (v.isEmpty()) return fallback;
        try { return LocalDate.parse(v, DateTimeFormatter.ISO_LOCAL_DATE); }
        catch (Exception e) { return fallback; }
    }
    public static void flash(HttpServletRequest req, String type, String message) {
        HttpSession s = req.getSession();
        s.setAttribute("flashType", type);
        s.setAttribute("flashMessage", message);
    }
    public static void success(HttpServletRequest req, String message) { flash(req, "success", message); }
    public static void error(HttpServletRequest req, String message) { flash(req, "error", message); }
    /** 把 Flash 提示转到 request 供 JSP 显示（只显示一次）。 */
    public static void moveFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("flashMessage") != null) {
            req.setAttribute("flashType", s.getAttribute("flashType"));
            req.setAttribute("flashMessage", s.getAttribute("flashMessage"));
            s.removeAttribute("flashType");
            s.removeAttribute("flashMessage");
        }
    }
    public static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
