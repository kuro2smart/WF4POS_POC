package th.co.muangthai.wf4pos.revamp.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.Arrays;
import java.util.stream.Collectors;

public final class StopwatchService {
    private static final Logger logger = LogManager.getLogger(StopwatchService.class);
    private final String methodName;
    private final long startTime;
    private final String processKey;

    public StopwatchService(final String methodName, final String processKey) {
        this.methodName = methodName;
        this.processKey = processKey;
        this.startTime = System.nanoTime();
    }

    public void logStart(final Object[] args) {
        final String argsString = Arrays.stream(args)
                .map(arg -> arg != null ? arg.toString() : "null")
                .collect(Collectors.joining(", "));

        logger.info("{} START: {} - Args: [{}]", processKey, methodName, argsString);
    }

    public void logInfo(final String textDescription) {
        logger.info("{} INFO: {} - Args: [{}]", processKey, methodName, textDescription);
    }

    public void logEnd() {
        final long durationNano = System.nanoTime() - startTime;
        final double durationSeconds = (double) durationNano / 1_000_000_000.0;
        final String formattedDuration = String.format("%.3f", durationSeconds);

        logger.info("{} END: {} - Duration: {} sec.", processKey, methodName, formattedDuration);
    }

    public void logException(final Exception e) {
        final long durationNano = System.nanoTime() - startTime;
        final double durationSeconds = (double) durationNano / 1_000_000_000.0;
        final String formattedDuration = String.format("%.3f", durationSeconds);

        logger.error("{} EXCEPTION: {} - Duration: {} sec. - Error: {}",
                processKey, methodName, formattedDuration, e.getMessage());
    }
}
