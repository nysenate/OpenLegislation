package gov.nysenate.openleg.api.config;

import gov.nysenate.openleg.api.BaseCtrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/", method = RequestMethod.GET)
public class MiscGetCtrl extends BaseCtrl {
    static final List<String> DOCS_PAGES = List.of(
            "index", "getting_started", "conventions", "migration", "keeping_up",
            "bills", "calendars", "agendas", "committees", "laws",
            "transcripts_floor", "transcripts_ph", "members", "agg_updates", "search_api"
    );

    private final String domainUrl;

    @Autowired
    public MiscGetCtrl(@Value("${domain.url}") String domainUrl) {
        this.domainUrl = domainUrl.replaceAll("/+$", "");
    }

    @RequestMapping(value = "sitemap.xml", produces = "application/xml")
    public String sitemap() {
        var strBuilder = new StringBuilder();
        strBuilder.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                  <url>
                    <loc>%s/</loc>
                  </url>
                """.formatted(domainUrl));
        for (String page : DOCS_PAGES) {
            strBuilder.append("""
                      <url>
                        <loc>%s/static/docs/html/%s.html</loc>
                      </url>
                    """.formatted(domainUrl, page));
        }
        strBuilder.append("</urlset>\n");
        return strBuilder.toString();
    }
}
