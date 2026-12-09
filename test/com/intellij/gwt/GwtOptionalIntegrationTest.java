package com.intellij.gwt;

import com.intellij.compiler.impl.BuildTargetScopeProvider;
import com.intellij.execution.JUnitPatcher;
import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.gwt.build.GwtBuildTargetScopeProvider;
import com.intellij.gwt.junit.GwtJUnitPatcher;
import com.intellij.gwt.sdk.GwtSdkType;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.codeInspection.LocalInspectionEP;
import com.intellij.gwt.run.GwtDevModeServerProvider;
import com.intellij.gwt.run.GwtRunConfigurationType;
import com.intellij.gwt.run.GwtRunConfigurationEditor;
import com.intellij.gwt.web.GwtWebUtil;
import com.intellij.gwt.web.GwtWebSupport;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.newvfs.impl.VfsRootAccess;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;

import java.io.File;

public class GwtOptionalIntegrationTest extends LightJavaCodeInsightFixtureTestCase {
  public void testCopiesWebXmlForGwtTests() throws Exception {
    var facet = GwtTestCase.addGwtFacet(getModule(), null);
    var directory = FileUtil.createTempDirectory("gwt-tests", "web-xml");
    try {
      var source = new File(directory, "web/WEB-INF/web.xml");
      FileUtil.writeToFile(source, "<web-app/>");
      VfsRootAccess.allowRootAccess(getTestRootDisposable(), directory.getAbsolutePath());
      assertNotNull(LocalFileSystem.getInstance().refreshAndFindFileByIoFile(source));
      GwtWebTestUtil.addWebFacet(facet, directory.getAbsolutePath(), "web/WEB-INF/web.xml");
      var support = GwtWebSupport.getInstance();
      assertNotNull(support);
      var output = new File(directory, "output");
      support.copyTestWebXml(facet, output);
      assertEquals(FileUtil.loadFile(source), FileUtil.loadFile(new File(output, "WEB-INF/web.xml")));
    }
    finally {
      FileUtil.delete(directory);
    }
  }

  public void testOptionalClassesAreVisibleToPluginClassLoader() throws Exception {
    var plugin = PluginManagerCore.getPlugin(PluginId.getId("com.intellij.gwt"));
    assertNotNull(plugin);
    ClassLoader loader = plugin.getPluginClassLoader();
    assertNotNull(Class.forName("com.intellij.javaee.ui.packaging.ExplodedWarArtifactType", true, loader));
    assertNotNull(Class.forName("org.jetbrains.debugger.sourcemap.SourceFileResolver", true, loader));
  }

  public void testBuildIntegrationsWithUltimate() {
    assertNotNull(GwtSdkType.findType("maven"));
    assertNotNull(GwtSdkType.findType("gradle"));
    assertTrue(BuildTargetScopeProvider.EP_NAME.getExtensionList().stream().anyMatch(GwtBuildTargetScopeProvider.class::isInstance));
    assertTrue(JUnitPatcher.JUNIT_PATCHER_EP.getExtensionList().stream().anyMatch(GwtJUnitPatcher.class::isInstance));
  }

  public void testRunConfigurationWithApplicationServers() {
    assertTrue(GwtWebUtil.isWebSupportAvailable());
    assertTrue(LocalInspectionEP.LOCAL_INSPECTION.getExtensionList().stream()
                 .anyMatch(inspection -> "GwtServiceNotRegistered".equals(inspection.shortName)));
    assertTrue(ConfigurationType.CONFIGURATION_TYPE_EP.getExtensionList().stream()
                 .anyMatch(type -> type.getId().equals("GWT.ConfigurationType")));
    assertFalse(GwtDevModeServerProvider.EP_NAME.getExtensionList().isEmpty());
    assertNotNull(GwtRunConfigurationType.getFactory().createTemplateConfiguration(getProject()));
    var editor = new GwtRunConfigurationEditor(getProject());
    try {
      assertNotNull(editor.getComponent());
    }
    finally {
      Disposer.dispose(editor);
    }
  }
}
