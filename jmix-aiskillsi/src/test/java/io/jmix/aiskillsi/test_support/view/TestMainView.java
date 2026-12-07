package io.jmix.aiskillsi.test_support.view;

import com.vaadin.flow.router.Route;
import io.jmix.flowui.app.main.StandardMainView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

/**
 * Minimal main view of the test application: the add-on view is routed with
 * {@code DefaultMainViewParent}, which resolves to the view registered as {@code MainView}.
 */
@Route("")
@ViewController(id = "MainView")
@ViewDescriptor(path = "test-main-view.xml")
public class TestMainView extends StandardMainView {
}
