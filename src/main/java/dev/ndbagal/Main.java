package dev.ndbagal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collector;

import static java.util.stream.Collectors.groupingBy;

public class Main {
  private static final Path FILE = Paths.get("measurements_1brc.txt");

  public static void main(String[] args) throws IOException {
    Collector<Measurement, MeasurementAggregator, ResultRow> collector = Collector.of(
        MeasurementAggregator::new,
        (a, m) -> {
          a.min = Math.min(a.min, m.value());
          a.max = Math.max(a.max, m.value());
          a.sum = a.sum + m.value();
          a.count++;
        },
        (agg1, agg2) -> {
          var res = new MeasurementAggregator();
          res.min = Math.min(agg1.min, agg2.min);
          res.max = Math.max(agg1.max, agg2.max);
          res.sum = agg1.sum + agg2.sum;
          res.count = agg1.count + agg2.count;

          return res;
        },
        agg -> new ResultRow(agg.min, (Math.round(agg.sum * 10.0) / 10.0) / agg.count, agg.sum)
    );

    Map<String, ResultRow> measurements = new TreeMap<>(
        Files.lines(Paths.get(FILE.toUri()))
            .map(l -> new Measurement(l.split(";")))
            .collect(groupingBy(Measurement::station, collector))
    );

    System.out.println(measurements);
  }

  private record ResultRow(double min, double mean, double max) {

    public String toString() {
      return round(min) + "/" + round(mean) + "/" + round(max);
    }

    private double round(double value) {
      return Math.round(value * 10.0) / 10.0;
    }
  }

  private static class MeasurementAggregator {
    private double min = Double.POSITIVE_INFINITY;
    private double max = Double.NEGATIVE_INFINITY;
    private double sum;
    private long count;
  }
}