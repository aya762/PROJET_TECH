package part2_intercontainers;

public class ProductEvaluator {
    private static final double PRICE_WEIGHT = 0.3;
    private static final double DELIVERY_TIME_WEIGHT = 0.2;
    private static final double QUALITY_WEIGHT = 0.2;
    private static final double USER_RATINGS_WEIGHT = 0.2;
    private static final double STOCK_WEIGHT = 0.1;

    public static double evaluateProduct(double price, double deliveryTime, 
                                         double quality, double userRatings, 
                                         double stockAvailability) {
        double normalizedPrice    = 1 - normalize(price, 100, 200);
        double normalizedDelivery = 1 - normalize(deliveryTime, 1, 10);
        double normalizedQuality  = normalize(quality, 1, 10);
        double normalizedRatings  = normalize(userRatings, 1, 5);
        double normalizedStock    = normalize(stockAvailability, 0, 100);

        return (PRICE_WEIGHT * normalizedPrice) +
               (DELIVERY_TIME_WEIGHT * normalizedDelivery) +
               (QUALITY_WEIGHT * normalizedQuality) +
               (USER_RATINGS_WEIGHT * normalizedRatings) +
               (STOCK_WEIGHT * normalizedStock);
    }

    private static double normalize(double value, double min, double max) {
        return (value - min) / (max - min);
    }
}