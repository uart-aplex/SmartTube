package com.google.android.exoplayer2.source.chunk;

import android.net.Uri;
import com.google.android.exoplayer2.C;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Only translation URLs generated for a YouTube WebVTT track are eligible. */
public final class CaptionFallback {
  private CaptionFallback() {}

  /** Back off only for native translations. Never shorten a server-requested wait. */
  public static long retryDelayMs(Uri uri, int errors, Map<String, List<String>> headers) {
    if (errors < 1 || errors > 2 || !supports(uri)) return C.TIME_UNSET;
    long delay = errors == 1 ? 5000L : 15000L;
    for (Map.Entry<String, List<String>> header : headers.entrySet()) {
      if (!"Retry-After".equalsIgnoreCase(header.getKey())) continue;
      for (String value : header.getValue()) {
        try {
          long seconds = Long.parseLong(value.trim());
          if (seconds < 0 || seconds > 60) return C.TIME_UNSET;
          delay = Math.max(delay, seconds * 1000L);
        } catch (NumberFormatException ignored) {
          // For an HTTP date or unknown format, conservatively skip the retry.
          return C.TIME_UNSET;
        }
      }
    }
    return delay;
  }

  public static boolean supports(Uri uri) {
    String host = uri.getHost();
    if (!"https".equals(uri.getScheme()) || host == null
        || !(host.equals("youtube.com") || host.endsWith(".youtube.com"))
        || !"/api/timedtext".equals(uri.getPath())
        || uri.getQueryParameters("tlang").size() != 1) return false;
    String source = uri.getQueryParameter("lang");
    String target = uri.getQueryParameter("tlang").toLowerCase(Locale.US);
    return source != null && source.matches("[a-zA-Z]{2,3}(-[a-zA-Z0-9]{2,8})*")
        && (target.equals("zh-hant") || target.equals("zh-hans") || target.equals("zh"));
  }

  public static Uri original(Uri uri) {
    // Preserve signed query bytes, ordering, and repeated parameters verbatim.
    StringBuilder query = new StringBuilder();
    for (String part : uri.getEncodedQuery().split("&", -1)) {
      if ("tlang".equals(Uri.decode(part.split("=", 2)[0]))) continue;
      if (query.length() > 0) query.append('&');
      query.append(part);
    }
    return uri.buildUpon().encodedQuery(query.toString()).build();
  }
}
