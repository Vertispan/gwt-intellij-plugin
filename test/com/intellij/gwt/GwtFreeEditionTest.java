package com.intellij.gwt;

import com.intellij.codeInspection.LocalInspectionEP;
import com.intellij.compiler.impl.BuildTargetScopeProvider;
import com.intellij.execution.JUnitPatcher;
import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.gwt.build.GwtBuildTargetScopeProvider;
import com.intellij.gwt.junit.GwtJUnitPatcher;
import com.intellij.gwt.module.GwtModulesManager;
import com.intellij.gwt.module.model.GwtModule;
import com.intellij.gwt.run.GwtDevModeServerProvider;
import com.intellij.gwt.sdk.GwtSdkType;
import com.intellij.gwt.web.GwtWebSupport;
import com.intellij.gwt.web.GwtWebUtil;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.psi.xml.XmlFile;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;

public class GwtFreeEditionTest extends LightJavaCodeInsightFixtureTestCase {
  public void testCoreLoadsWithoutUltimate() {
    assertTrue(PluginManagerCore.getLoadedPlugins().stream()
                 .anyMatch(plugin -> plugin.getPluginId().equals(PluginId.getId("com.intellij.gwt"))));
    for (String id : new String[]{"com.intellij.modules.ultimate", "com.intellij.modules.idea.ultimate",
      "com.intellij.javaee.web", "com.intellij.javaee.app.servers.integration", "JavaScriptDebugger"}) {
      assertFalse(id, PluginManagerCore.getLoadedPlugins().stream()
        .anyMatch(plugin -> plugin.getPluginId().equals(PluginId.getId(id))));
    }
    assertFalse(GwtWebUtil.isWebSupportAvailable());
  }

  public void testOptionalExtensionsAreNotRegistered() {
    assertFalse(ConfigurationType.CONFIGURATION_TYPE_EP.getExtensionList().stream()
                  .anyMatch(type -> type.getId().equals("GWT.ConfigurationType")));
    assertFalse(LocalInspectionEP.LOCAL_INSPECTION.getExtensionList().stream()
                  .anyMatch(inspection -> "GwtServiceNotRegistered".equals(inspection.shortName)));
    assertEmpty(GwtDevModeServerProvider.EP_NAME.getExtensionList());
  }

  public void testBuildIntegrationsAreAvailable() {
    assertNotNull(GwtSdkType.findType("maven"));
    assertNotNull(GwtSdkType.findType("gradle"));
    assertNotNull(ActionManager.getInstance().getAction("GWT.GenerateCompileReport"));
    assertTrue(BuildTargetScopeProvider.EP_NAME.getExtensionList().stream().anyMatch(GwtBuildTargetScopeProvider.class::isInstance));
    assertTrue(JUnitPatcher.JUNIT_PATCHER_EP.getExtensionList().stream().anyMatch(GwtJUnitPatcher.class::isInstance));
  }

  public void testFacetAndModuleModelWithoutWebServices() {
    GwtTestCase.addGwtFacet(getModule(), null);
    assertNull(GwtWebSupport.getInstance());
    XmlFile file = (XmlFile)myFixture.addFileToProject("sample/App.gwt.xml", "<module rename-to=\"sample\"><source path=\"client\"/></module>");
    GwtModule module = GwtModulesManager.getInstance(getProject()).getGwtModule(file);
    assertNotNull(module);
    assertEquals("sample.App", module.getQualifiedName());
    assertEquals("sample", module.getOutputName());
    assertNull(GwtWebUtil.getRelativeToWebRootPath(file.getVirtualFile(), getProject()));
  }
}
