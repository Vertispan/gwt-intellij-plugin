package com.intellij.gwt.run;

import com.intellij.execution.process.ProcessHandler;
import com.intellij.openapi.util.Key;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class GwtCodeServerUrls {
  static final String READY_PREFIX = "The code server is ready at ";
  private static final URI DEFAULT_ORIGIN = URI.create("http://localhost:9876");
  private static final Key<URI> ORIGIN_KEY = Key.create("gwt.codeServerOrigin");

  private GwtCodeServerUrls() { }

  static void recordReadyLine(ProcessHandler process, String line) {
    URI origin = parseReadyLine(line);
    if (origin != null) {
      process.putUserData(ORIGIN_KEY, origin);
    }
  }

  private static @Nullable URI parseReadyLine(String line) {
    if (!line.startsWith(READY_PREFIX)) return null;
    try {
      URI url = URI.create(line.substring(READY_PREFIX.length()).trim());
      String scheme = url.getScheme();
      String host = url.getHost();
      int port = url.getPort();
      if (!("http".equals(scheme) || "https".equals(scheme)) || host == null || port < 1 || port > 65535 ||
          url.getRawUserInfo() != null || url.getRawQuery() != null || url.getRawFragment() != null ||
          !(url.getRawPath().isEmpty() || "/".equals(url.getRawPath()))) {
        return null;
      }
      return new URI(scheme, null, host, port, null, null, null);
    }
    catch (IllegalArgumentException | URISyntaxException ignored) {
      return null;
    }
  }

  static List<URI> getOrigins(ProcessHandler[] runningProcesses) {
    Set<URI> origins = new LinkedHashSet<>();
    origins.add(DEFAULT_ORIGIN);
    for (ProcessHandler process : runningProcesses) {
      URI origin = process.getUserData(ORIGIN_KEY);
      if (origin != null && !process.isProcessTerminated()) {
        origins.add(origin);
      }
    }
    return List.copyOf(origins);
  }
}
