package com.exam;

public class UserSession {
    private static String loggedInEmail;
    private static String loggedInRegNo;

    public static void setSession(String email, String regNo) {
        loggedInEmail = email;
        loggedInRegNo = regNo;
    }

    public static String getLoggedInEmail() {
        return loggedInEmail != null ? loggedInEmail : "Student";
    }

    public static String getLoggedInRegNo() {
        return loggedInRegNo != null ? loggedInRegNo : "Unknown";
    }

    public static void clearSession() {
        loggedInEmail = null;
        loggedInRegNo = null;
    }
}
