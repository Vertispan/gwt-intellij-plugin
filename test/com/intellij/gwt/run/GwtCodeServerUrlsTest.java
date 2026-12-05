package com.intellij.gwt.run;

import com.intellij.execution.process.NopProcessHandler;
import com.intellij.execution.process.ProcessHandler;
import junit.framework.TestCase;

import java.net.URI;
import java.util.List;

public class GwtCodeServerUrlsTest extends TestCase {
  public void testKeepsIndependentRunningOrigins() {
    var first = new NopProcessHandler();
    var second = new NopProcessHandler();
    first.startNotify();
    second.startNotify();
    GwtCodeServerUrls.recordReadyLine(first, "The code server is ready at http://code.example:16789/");
    GwtCodeServerUrls.recordReadyLine(second, "The code server is ready at https://[::1]:17890/");
    assertEquals(List.of(URI.create("http://localhost:9876"), URI.create("http://code.example:16789"),
                         URI.create("https://[::1]:17890")), GwtCodeServerUrls.getOrigins(new ProcessHandler[]{first, second}));
    first.destroyProcess();
    assertEquals(List.of(URI.create("http://localhost:9876"), URI.create("https://[::1]:17890")),
                 GwtCodeServerUrls.getOrigins(new ProcessHandler[]{first, second}));
    second.destroyProcess();
  }

  public void testRejectsUnrelatedOrMalformedReadyLines() {
    var process = new NopProcessHandler();
    for (String line : List.of("App ready at http://code.example:12345/",
                               "The code server is ready at http://code.example:0/",
                               "The code server is ready at http://code.example:12345/app",
                               "The code server is ready at file:///tmp/sourcemaps",
                               "The code server is ready at http://user@code.example:12345/")) {
      GwtCodeServerUrls.recordReadyLine(process, line);
    }
    assertEquals(List.of(URI.create("http://localhost:9876")), GwtCodeServerUrls.getOrigins(new ProcessHandler[]{process}));
  }
}
