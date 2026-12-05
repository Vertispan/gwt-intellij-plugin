package com.intellij.gwt;

import com.intellij.execution.JUnitPatcher;
import com.intellij.execution.configurations.JavaParameters;
import com.intellij.facet.impl.DefaultFacetsProvider;
import com.intellij.facet.ui.FacetEditorContext;
import com.intellij.facet.ui.FacetEditorValidator;
import com.intellij.facet.ui.FacetValidatorsManager;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.vfs.newvfs.impl.VfsRootAccess;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.PsiManager;
import com.intellij.testFramework.IndexingTestUtil;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.intellij.util.ui.UIUtil;
import com.intellij.gwt.facet.GwtFacet;
import com.intellij.gwt.facet.GwtFacetEditor;
import com.intellij.gwt.facet.GwtFacetArtifactValidator;
import com.intellij.gwt.junit.GwtJUnitPatcher;
import com.intellij.gwt.make.GwtCompilerPaths;
import com.intellij.gwt.module.GwtModulesManager;
import com.intellij.gwt.run.GwtClasspathUtil;
import com.intellij.gwt.web.GwtWebUtil;

import javax.swing.JComponent;
import javax.swing.JTable;
import java.awt.Component;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** Exercise Web-independent integrations in both the full and free IDEA runtimes. */
public class GwtCoreIntegrationTest extends LightJavaCodeInsightFixtureTestCase {
  private GwtFacet facet;

  @Override
  protected void setUp() throws Exception {
    super.setUp();
    VfsRootAccess.allowRootAccess(getTestRootDisposable(), GwtTestCase.getGwtTestDataPath());
    facet = GwtTestCase.addGwtFacet(getModule(), null);
    myFixture.addClass("package sample.client; public class Client {}");
    myFixture.addFileToProject("sample/App.gwt.xml",
      "<module><source path=\"client\"/><entry-point class=\"sample.client.Client\"/></module>");
    IndexingTestUtil.waitUntilIndexesAreReady(getProject());
  }

  public void testGwtJUnitParametersArePatched() {
    myFixture.addClass("package com.google.gwt.junit.client; public abstract class GWTTestCase {}");
    myFixture.addClass("package sample.client; public class ClientTest extends com.google.gwt.junit.client.GWTTestCase {}");
    IndexingTestUtil.waitUntilIndexesAreReady(getProject());
    JUnitPatcher patcher = JUnitPatcher.JUNIT_PATCHER_EP.getExtensionList().stream()
      .filter(GwtJUnitPatcher.class::isInstance).findFirst().orElse(null);
    assertNotNull("Core GWT JUnit patcher must be registered", patcher);

    JavaParameters parameters = new JavaParameters();
    patcher.patchJavaParameters(getModule(), parameters);

    var sources = GwtClasspathUtil.getSourceRootsOfGwtModules(getModule(), false).getPathList();
    assertFalse(sources.isEmpty());
    assertTrue(parameters.getClassPath().getPathList().containsAll(sources));
    assertContainsElements(parameters.getClassPath().getPathList(), facet.getConfiguration().getSdk().getDevJarPath());
    String arguments = parameters.getVMParametersList().getPropertyValue("gwt.args");
    assertNotNull(arguments);
    assertTrue(arguments, arguments.contains("-gen \"" + GwtCompilerPaths.getTestGenDirectory(getModule()).getAbsolutePath() + "\""));
    assertTrue(arguments, arguments.contains(facet.getSdkVersion().getCompilerOutputDirParameterName() + " \"" +
      GwtCompilerPaths.getTestOutputDirectory(getModule()).getAbsolutePath() + "\""));
  }

  public void testModuleCompilationControlsRemainAvailable() {
    var configuration = facet.getConfiguration();
    configuration.setModuleCompilationEnabled("sample.App", false);
    configuration.setPackagingRelativePath("sample.App", "custom-output");
    if (!GwtWebUtil.isWebSupportAvailable()) configuration.setWebFacetName("existing-web");

    List<FacetEditorValidator> validators = new ArrayList<>();
    GwtFacetEditor editor = new GwtFacetEditor(editorContext(), new FacetValidatorsManager() {
      @Override
      public void registerValidator(FacetEditorValidator validator, JComponent... components) {
        validators.add(validator);
      }
      @Override
      public void validate() {}
    }, configuration);
    try {
      assertTrue("Core output validation must be registered", validators.stream().anyMatch(GwtFacetArtifactValidator.class::isInstance));
      editor.reset();
      JComponent component = editor.createComponent();
      JTable table = UIUtil.findComponentOfType(component, JTable.class);
      assertNotNull(table);
      for (Component ancestor = table; ancestor != null; ancestor = ancestor.getParent()) {
        assertTrue("Compilation controls are hidden by " + ancestor.getClass().getSimpleName(), ancestor.isVisible());
      }
      assertEquals(3, table.getColumnCount());
      assertEquals(1, table.getRowCount());
      assertEquals("sample.App", table.getValueAt(0, 1));
      assertEquals(Boolean.FALSE, table.getValueAt(0, 0));
      assertTrue(table.isCellEditable(0, 0));
      table.setValueAt(Boolean.TRUE, 0, 0);
      assertEquals("custom-output", table.getValueAt(0, 2));
      assertTrue(table.isCellEditable(0, 2));
      table.setValueAt("edited-output", 0, 2);
      assertTrue(editor.isModified());
      editor.apply();

      XmlFile file = (XmlFile)PsiManager.getInstance(getProject())
        .findFile(myFixture.findFileInTempDir("sample/App.gwt.xml"));
      var module = GwtModulesManager.getInstance(getProject()).getGwtModule(file);
      assertNotNull(module);
      assertTrue(configuration.isModuleCompilationEnabled(module));
      assertEquals("edited-output", configuration.getPackagingRelativePath(module));
      if (!GwtWebUtil.isWebSupportAvailable()) assertEquals("existing-web", configuration.getWebFacetName());
    }
    finally {
      editor.disposeUIResources();
    }
  }

  private FacetEditorContext editorContext() {
    return (FacetEditorContext)Proxy.newProxyInstance(FacetEditorContext.class.getClassLoader(),
      new Class<?>[]{FacetEditorContext.class}, (proxy, method, arguments) -> switch (method.getName()) {
        case "getProject" -> getProject();
        case "getModule" -> getModule();
        case "getFacet" -> facet;
        case "getFacetName" -> facet.getName();
        case "getFacetsProvider" -> DefaultFacetsProvider.INSTANCE;
        case "getRootModel" -> ModuleRootManager.getInstance(getModule());
        case "isNewFacet" -> false;
        default -> throw new UnsupportedOperationException(method.getName());
      });
  }
}
