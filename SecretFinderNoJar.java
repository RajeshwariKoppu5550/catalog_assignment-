import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SecretFinderNoJar {

    private static class Point {
        final BigInteger x;
        final BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * A simple parser to find a value for a key within a specific point's block.
     * Example: Finds "base" or "value" for the point with key "1", "2", etc.
     */
    private static String parseValueFromPoint(String json, int pointKey, String valueKey) {
        // Pattern to find a block like "1": { ... } and extract a value from it
        Pattern blockPattern = Pattern.compile("\"" + pointKey + "\":\\s*\\{([^}]+)\\}");
        Matcher blockMatcher = blockPattern.matcher(json);

        if (blockMatcher.find()) {
            String blockContent = blockMatcher.group(1);
            // Pattern to find a key-value pair like "base": "10"
            Pattern valuePattern = Pattern.compile("\"" + valueKey + "\":\\s*\"([a-zA-Z0-9]+)\"");
            Matcher valueMatcher = valuePattern.matcher(blockContent);
            if (valueMatcher.find()) {
                return valueMatcher.group(1);
            }
        }
        throw new RuntimeException("Could not parse " + valueKey + " for point " + pointKey);
    }

    /**
     * A simple parser to find the value of "k".
     */
    private static int parseK(String json) {
        Pattern kPattern = Pattern.compile("\"k\":\\s*(\\d+)");
        Matcher kMatcher = kPattern.matcher(json);
        if (kMatcher.find()) {
            return Integer.parseInt(kMatcher.group(1));
        }
        throw new RuntimeException("Could not parse k");
    }

    public static void main(String[] args) {
        String jsonInput = "{\"keys\":{\"n\":10,\"k\":7},\"1\":{\"base\":\"6\",\"value\":\"13444211440455345511\"},\"2\":{\"base\":\"15\",\"value\":\"aed7015a346d63\"},\"3\":{\"base\":\"15\",\"value\":\"6aeeb69631c227c\"},\"4\":{\"base\":\"16\",\"value\":\"e1b5e05623d881f\"},\"5\":{\"base\":\"8\",\"value\":\"316034514573652620673\"},\"6\":{\"base\":\"3\",\"value\":\"2122212201122002221120200210011020220200\"},\"7\":{\"base\":\"3\",\"value\":\"20120221122211000100210021102001201112121\"},\"8\":{\"base\":\"6\",\"value\":\"20220554335330240002224253\"},\"9\":{\"base\":\"12\",\"value\":\"45153788322a1255483\"},\"10\":{\"base\":\"7\",\"value\":\"1101613130313526312514143\"}}";

        int k = parseK(jsonInput);
        List<Point> points = new ArrayList<>();

        for (int i = 1; i <= k; i++) {
            BigInteger x = BigInteger.valueOf(i);
            int base = Integer.parseInt(parseValueFromPoint(jsonInput, i, "base"));
            String valueStr = parseValueFromPoint(jsonInput, i, "value");
            BigInteger y = new BigInteger(valueStr, base);
            points.add(new Point(x, y));
        }

        BigInteger secretC = BigInteger.ZERO;

        for (int j = 0; j < k; j++) {
            Point currentPoint = points.get(j);
            BigInteger yj = currentPoint.y;
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) {
                    continue;
                }
                BigInteger xi = points.get(i).x;
                BigInteger xj = currentPoint.x;
                numerator = numerator.multiply(xi.negate());
                denominator = denominator.multiply(xj.subtract(xi));
            }

            BigInteger lagrangeBasis = numerator.divide(denominator);
            BigInteger term = yj.multiply(lagrangeBasis);
            secretC = secretC.add(term);
        }

        System.out.println(secretC);
    }
}