public final class Validator {
    private Validator() { }

    public static String name(String n) {
        if (n == null || n.trim().isEmpty()) return "Full name is required.";
        if (n.trim().length() > 40) return "Full name is too long (40 letters max).";
        return null;
    }

    public static String username(String u) {
        if (u == null || !u.matches("[a-z0-9_]{4,20}")) {
            return "Username must be 4-20 characters: small letters, numbers or underscore.";
        }
        return null;
    }

    public static String password(String p) {
        if (p == null || p.length() < 6) return "Password must be at least 6 characters.";
        return null;
    }

    public static String phone(String p, boolean required) {
        String t = p == null ? "" : p.trim();
        if (t.isEmpty()) return required ? "Contact number is required for store pickup." : null;
        String digits = t.replaceAll("[^0-9]", "");
        if (!t.matches("[0-9+ \\-]+") || digits.length() < 10 || digits.length() > 13) {
            return "Enter a valid contact number (e.g. 09171234567).";
        }
        return null;
    }

    public static String email(String e) {
        String t = e == null ? "" : e.trim();
        if (t.isEmpty()) return null;
        return t.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") ? null : "Enter a valid email address.";
    }
}
