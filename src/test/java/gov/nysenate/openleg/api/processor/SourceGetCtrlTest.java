package gov.nysenate.openleg.api.processor;

import com.fasterxml.jackson.databind.JsonNode;
import gov.nysenate.openleg.common.dao.SortOrder;
import gov.nysenate.openleg.processors.bill.LegDataFragment;
import gov.nysenate.openleg.processors.bill.LegDataFragmentType;
import gov.nysenate.openleg.processors.bill.SourceFile;
import gov.nysenate.openleg.processors.sourcefile.SourceFileRefDao;
import gov.nysenate.openleg.processors.sourcefile.sobi.LegDataFragmentDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static gov.nysenate.openleg.api.CtrlTestSupport.*;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Paging of a source file's fragments. */
public class SourceGetCtrlTest {
    private static final String FILE_NAME = "2026-05-22-10.00.00.000000_BILLSTAT_S00123.XML";
    private static final String FRAGMENTS = "/api/3/sources/" + FILE_NAME;

    private LegDataFragmentDao fragmentDao;
    private MockMvc mvc;

    @Before
    public void setUp() {
        fragmentDao = mock(LegDataFragmentDao.class);
        mvc = mockMvc(new SourceGetCtrl(mock(SourceFileRefDao.class), fragmentDao));
    }

    @After
    public void tearDown() {
        unbindSubject();
    }

    @Test
    public void pageKeepsFragmentOrder() throws Exception {
        returnFragments(5);
        JsonNode body = ok(mvc, FRAGMENTS, "limit", "2", "offset", "3");
        assertPage(body, 5, 3, 4);
        assertEquals(2, body.get("limit").asInt());
        assertEquals(List.of("F3", "F4"), itemFields(body, "/sourceId"));
    }

    @Test
    public void defaultsToHundred() throws Exception {
        returnFragments(101);
        JsonNode body = ok(mvc, FRAGMENTS);
        assertPage(body, 101, 1, 100);
        assertEquals(100, body.get("limit").asInt());
        assertEquals(fragmentIds(1, 100), itemFields(body, "/sourceId"));
    }

    @Test
    public void smallFileIsWholeWithoutLimit() throws Exception {
        returnFragments(5);
        JsonNode body = ok(mvc, FRAGMENTS);
        assertPage(body, 5, 1, 5);
        assertEquals(fragmentIds(1, 5), itemFields(body, "/sourceId"));
    }

    @Test
    public void rejectsDisallowedLimits() throws Exception {
        returnFragments(5);
        assertRejectsDisallowedLimits(mvc, FRAGMENTS);
    }

    /** The file has fragments F1 to F{count}, which the DAO returns in that order. */
    private void returnFragments(int count) {
        SourceFile file = mock(SourceFile.class);
        when(file.getPublishedDateTime()).thenReturn(LocalDateTime.of(2026, 5, 22, 10, 0));
        List<LegDataFragment> fragments = IntStream.rangeClosed(1, count)
                .mapToObj(i -> new LegDataFragment("F" + i, file, LegDataFragmentType.BILLSTAT, "text " + i, i))
                .toList();
        when(fragmentDao.getLegDataFragments(FILE_NAME, SortOrder.ASC)).thenReturn(fragments);
    }

    private static List<String> fragmentIds(int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(i -> "F" + i).toList();
    }
}
