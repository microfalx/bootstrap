package net.microfalx.bootstrap.dataset.controller;

import net.microfalx.bootstrap.web.controller.AbstractControllerTestCase;
import net.microfalx.bootstrap.web.controller.HomeController;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;

@ContextConfiguration(classes = {HomeController.class})
@WebMvcTest(HomeController.class)
class DataSetControllerTest extends AbstractControllerTestCase {

}