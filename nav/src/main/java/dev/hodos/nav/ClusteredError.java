package dev.hodos.nav;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/**
 * The mean of paired differences with its standard error clustered by repository: the factor
 * G/(G-1) and bounds from Student's t with G-1 degrees of freedom (arXiv 2411.00640, equations 4
 * and 8; Cameron and Miller 2015, section VI).
 */
public record ClusteredError(
    double mean, OptionalDouble error, double low, double high, int clusters) {

  public static final int FEW = 50;

  private static final int LEAST = 2;

  public static ClusteredError of(List<Paired> differences) {
    int n = differences.size();
    double mean = differences.stream().mapToDouble(Paired::difference).average().orElse(0);
    Map<String, Double> residuals =
        differences.stream()
            .collect(
                Collectors.groupingBy(
                    Paired::cluster, Collectors.summingDouble(each -> each.difference() - mean)));
    int clusters = residuals.size();
    if (clusters < LEAST) {
      return new ClusteredError(mean, OptionalDouble.empty(), mean, mean, clusters);
    }
    double sum = residuals.values().stream().mapToDouble(each -> each * each).sum();
    double error = Math.sqrt((double) clusters / (clusters - 1) * sum) / n;
    double t = t975(clusters - 1);
    return new ClusteredError(
        mean, OptionalDouble.of(error), mean - t * error, mean + t * error, clusters);
  }

  private static double t975(int freedom) {
    double[] quantiles = {
      12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228, 2.201, 2.179, 2.160,
      2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086, 2.080, 2.074, 2.069, 2.064, 2.060, 2.056,
      2.052, 2.048, 2.045, 2.042
    };
    return quantiles[Math.min(freedom, quantiles.length) - 1];
  }

  public boolean few() {
    return clusters < FEW;
  }

  public String text() {
    return String.format(
        Locale.ROOT,
        "clustered error %s, 95%% from %.2f to %.2f over %d clusters%s",
        error.stream()
            .mapToObj(each -> String.format(Locale.ROOT, "%.2f", each))
            .findFirst()
            .orElse("unknown"),
        low,
        high,
        clusters,
        few() ? ", few clusters" : "");
  }
}
