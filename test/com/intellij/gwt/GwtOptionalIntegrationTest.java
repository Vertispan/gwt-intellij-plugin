package com.intellij.gwt;

import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.gwt.run.GwtDevModeServerProvider;
import com.intellij.gwt.run.GwtRunConfigurationEditor;
import com.intellij.gwt.run.GwtRunConfigurationType;
import com.intellij.openapi.util.Disposer;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;

public class GwtOptionalIntegrationTest extends LightJavaCodeInsightFixtureTestCase {
  public void testRunConfigurationWithApplicationServers() {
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
