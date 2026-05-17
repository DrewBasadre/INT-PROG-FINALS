package likha.storage;

public final class PipeCodec {
    private PipeCodec() {
    }

    public static String encode(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("%", "%25")
                .replace("|", "%7C")
                .replace("\r", "%0D")
                .replace("\n", "%0A");
    }

    public static String decode(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '%' && i + 2 < value.length()) {
                String token = value.substring(i, i + 3);
                switch (token) {
                    case "%25" -> {
                        result.append('%');
                        i += 2;
                    }
                    case "%7C" -> {
                        result.append('|');
                        i += 2;
                    }
                    case "%0D" -> {
                        result.append('\r');
                        i += 2;
                    }
                    case "%0A" -> {
                        result.append('\n');
                        i += 2;
                    }
                    default -> result.append(current);
                }
            } else {
                result.append(current);
            }
        }
        return result.toString();
    }
}
