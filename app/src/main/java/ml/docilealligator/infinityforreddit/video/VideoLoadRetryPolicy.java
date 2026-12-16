package ml.docilealligator.infinityforreddit.video;

import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;

/** Retries temporary media failures while keeping the current source and quality selection. */
@OptIn(markerClass = UnstableApi.class)
public final class VideoLoadRetryPolicy extends DefaultLoadErrorHandlingPolicy {
    private static final int MAX_RETRIES = 6;

    public VideoLoadRetryPolicy() {
        super(MAX_RETRIES);
    }

    @Override
    public long getRetryDelayMsFor(LoadErrorInfo info) {
        if (info.errorCount > MAX_RETRIES || super.getRetryDelayMsFor(info) == C.TIME_UNSET) {
            return C.TIME_UNSET;
        }
        if (info.exception instanceof HttpDataSource.InvalidResponseCodeException) {
            int status = ((HttpDataSource.InvalidResponseCodeException) info.exception).responseCode;
            if (status != 408 && status != 429 && status < 500) {
                return C.TIME_UNSET;
            }
        }
        return Math.min(15_000L, 1_000L << Math.max(0, info.errorCount - 1));
    }
}
