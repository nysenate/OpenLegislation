package gov.nysenate.openleg.api.ui;

import org.junit.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class DocsPageCtrlTest {
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new DocsPageCtrl()).build();

    @Test
    public void docsPathsRedirectToHtmlIndex() throws Exception {
        for (String path : new String[]{"/docs", "/docs/", "/static/docs/html", "/static/docs/html/"}) {
            mvc.perform(get(path))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrl("/static/docs/html/index.html"));
        }
    }

    @Test
    public void docsRedirectPreservesContextPath() throws Exception {
        mvc.perform(get("/legislation/static/docs/html/").contextPath("/legislation"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/legislation/static/docs/html/index.html"));
    }
}
