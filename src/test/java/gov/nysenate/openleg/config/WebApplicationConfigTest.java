package gov.nysenate.openleg.config;

import org.junit.Test;
import org.springframework.core.io.FileSystemResourceLoader;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.StaticWebApplicationContext;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.handler.AbstractHandlerMapping;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;
import org.springframework.web.util.ServletRequestPathUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class WebApplicationConfigTest {
    @Test
    public void staticRootFilesAreServedFromStaticDirectory() throws Exception {
        var servletContext = new MockServletContext("src/main/webapp", new FileSystemResourceLoader());
        var appContext = new StaticWebApplicationContext();
        appContext.setServletContext(servletContext);
        appContext.refresh();

        var registry = new ResourceHandlerRegistry(appContext, servletContext);
        new WebApplicationConfig(new ApplicationConfig()).addResourceHandlers(registry);

        AbstractHandlerMapping mapping = getHandlerMapping(registry);
        mapping.setApplicationContext(appContext);

        assertStaticFileServed(mapping, servletContext, "/robots.txt", "Sitemap: https://legislation.nysenate.gov/sitemap.xml");
        assertStaticFileServed(mapping, servletContext, "/llms.txt", "# Open Legislation API");
    }

    private static AbstractHandlerMapping getHandlerMapping(ResourceHandlerRegistry registry) throws Exception {
        var method = ResourceHandlerRegistry.class.getDeclaredMethod("getHandlerMapping");
        method.setAccessible(true);
        return (AbstractHandlerMapping) method.invoke(registry);
    }

    private static void assertStaticFileServed(AbstractHandlerMapping mapping, MockServletContext servletContext,
                                               String path, String expectedSnippet)
            throws Exception {
        var request = new MockHttpServletRequest(servletContext, "GET", path);
        ServletRequestPathUtils.parseAndCache(request);
        var response = new MockHttpServletResponse();

        HandlerExecutionChain chain = mapping.getHandler(request);
        assertNotNull("Expected resource handler for " + path, chain);
        assertTrue(chain.getHandler() instanceof ResourceHttpRequestHandler);

        var handler = (ResourceHttpRequestHandler) chain.getHandler();
        for (HandlerInterceptor interceptor : chain.getInterceptorList()) {
            assertTrue(interceptor.preHandle(request, response, handler));
        }
        handler.setServletContext(servletContext);
        handler.afterPropertiesSet();
        handler.handleRequest(request, response);

        assertEquals("Expected 200 OK for " + path, 200, response.getStatus());
        assertTrue("Expected " + path + " to contain: " + expectedSnippet,
                response.getContentAsString().contains(expectedSnippet));
    }
}
