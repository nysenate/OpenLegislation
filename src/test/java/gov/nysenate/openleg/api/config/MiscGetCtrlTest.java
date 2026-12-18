package gov.nysenate.openleg.api.config;

import org.junit.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class MiscGetCtrlTest {
    private static final String DOMAIN_URL = "https://legislation.nysenate.gov";
    private static final String SITEMAP_NS = "http://www.sitemaps.org/schemas/sitemap/0.9";
    private static final Path DOCS_RST_DIR = Path.of("docs/api");
    private static final Path DOCS_HTML_DIR = Path.of("src/main/webapp/static/docs/html");
    private static final Path LLMS_TXT = Path.of("src/main/webapp/static/llms.txt");

    @Test
    public void sitemapListsHomepageAndAllPublishedDocPages() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new MiscGetCtrl(DOMAIN_URL)).build();
        MvcResult result = mvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andReturn();

        List<String> locs = parseSitemapLocs(result.getResponse().getContentAsString());

        List<String> expected = new ArrayList<>();
        expected.add(DOMAIN_URL + "/");
        for (String page : MiscGetCtrl.DOCS_PAGES) {
            expected.add(DOMAIN_URL + "/static/docs/html/" + page + ".html");
        }
        assertEquals(expected, locs);
    }

    @Test
    public void sitemapStripsTrailingSlashFromDomainUrl() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new MiscGetCtrl(DOMAIN_URL + "/")).build();
        MvcResult result = mvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andReturn();

        List<String> locs = parseSitemapLocs(result.getResponse().getContentAsString());
        assertEquals(DOMAIN_URL + "/", locs.get(0));
        assertEquals(DOMAIN_URL + "/static/docs/html/index.html", locs.get(1));
    }

    @Test
    public void sitemapMatchesDocsSourcesAndExistingHtmlFiles() throws Exception {
        Set<String> rstPages = new LinkedHashSet<>();
        try (Stream<Path> files = Files.list(DOCS_RST_DIR)) {
            files.map(p -> p.getFileName().toString())
                    .filter(name -> name.endsWith(".rst"))
                    .map(name -> name.substring(0, name.length() - ".rst".length()))
                    .sorted()
                    .forEach(rstPages::add);
        }
        assertFalse("Expected Sphinx .rst files in " + DOCS_RST_DIR, rstPages.isEmpty());

        Set<String> sitemapPages = new LinkedHashSet<>(MiscGetCtrl.DOCS_PAGES);
        assertEquals("Sitemap doc pages must match docs/api/*.rst", rstPages, sitemapPages);

        for (String page : MiscGetCtrl.DOCS_PAGES) {
            Path htmlFile = DOCS_HTML_DIR.resolve(page + ".html");
            assertTrue("Missing built HTML doc for sitemap entry: " + htmlFile, Files.isRegularFile(htmlFile));
        }
        assertFalse(sitemapPages.contains("reference"));
        assertFalse(sitemapPages.contains("genindex"));
        assertFalse(sitemapPages.contains("search"));
    }

    @Test
    public void llmsTxtListsEveryPublishedDocSourceAndLinksExist() throws Exception {
        String content = Files.readString(LLMS_TXT);
        Pattern linkPattern = Pattern.compile("\\(https://legislation\\.nysenate\\.gov/static/docs/html/([^)]+)\\)");
        Matcher matcher = linkPattern.matcher(content);

        Set<String> linkedPages = new LinkedHashSet<>();
        while (matcher.find()) {
            String relPath = matcher.group(1);
            Path target = DOCS_HTML_DIR.resolve(relPath);
            assertTrue("llms.txt link target does not exist: " + target, Files.isRegularFile(target));
            if (relPath.startsWith("_sources/") && relPath.endsWith(".rst.txt")) {
                linkedPages.add(relPath.substring("_sources/".length(), relPath.length() - ".rst.txt".length()));
            }
        }
        assertEquals("llms.txt must link every published doc page", new LinkedHashSet<>(MiscGetCtrl.DOCS_PAGES),
                linkedPages);
    }

    private static List<String> parseSitemapLocs(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        assertEquals("urlset", doc.getDocumentElement().getLocalName());
        assertEquals(SITEMAP_NS, doc.getDocumentElement().getNamespaceURI());

        NodeList locNodes = doc.getElementsByTagNameNS(SITEMAP_NS, "loc");
        List<String> locs = new ArrayList<>(locNodes.getLength());
        for (int i = 0; i < locNodes.getLength(); i++) {
            locs.add(locNodes.item(i).getTextContent().trim());
        }
        return locs;
    }
}
