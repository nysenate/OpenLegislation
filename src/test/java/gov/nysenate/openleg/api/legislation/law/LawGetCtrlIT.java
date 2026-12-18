package gov.nysenate.openleg.api.legislation.law;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import gov.nysenate.openleg.api.legislation.law.view.*;
import gov.nysenate.openleg.api.response.ListViewResponse;
import gov.nysenate.openleg.api.response.ViewObjectResponse;
import gov.nysenate.openleg.api.response.error.ErrorCode;
import gov.nysenate.openleg.api.response.error.ViewObjectErrorResponse;
import gov.nysenate.openleg.legislation.law.LawDocumentType;
import gov.nysenate.openleg.legislation.law.dao.LawDocumentNotFoundEx;
import gov.nysenate.openleg.legislation.law.dao.LawTreeNotFoundEx;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static gov.nysenate.openleg.legislation.law.LawChapterCode.*;
import static org.junit.Assert.*;

public class LawGetCtrlIT extends LawCtrlBaseIT {

    @Autowired
    private LawGetCtrl testCtrl;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void getAllLawsTest() {
        loadTestData(true, TEST_LAW_IDS);
        ImmutableList<?> genericAllLaws = ((ListViewResponse<?>)testCtrl.getLaws(testRequest)).getResult().getItems();
        assertTrue(TEST_LAW_IDS.length <= genericAllLaws.size());
        List<String> lawIds = new ArrayList<>();
        for (Object o : genericAllLaws)
            lawIds.add(((LawInfoView)o).getLawId());
        for (String lawId : TEST_LAW_IDS)
            assertTrue(lawIds.contains(lawId));
    }

    @Test
    public void getLawTreeTest() {
        loadTestData(true, EHC.name());
        loadTestData(true, CMA.name());
        loadTestData(true, CMS.name());
        ViewObjectResponse<?> genericTree = (ViewObjectResponse<?>)testCtrl.getLawTree(EHC.name(), null, null, null, false);
        LawTreeView tree = ((LawTreeView) genericTree.getResult());
        ImmutableList<LawNodeView> nodes = tree.getDocuments().getDocuments().getItems();
        for (int i = 1; i <= 4; i++) {
            assertEquals(Integer.toString(i), nodes.get(i-1).getFromSection());
            assertEquals(Integer.toString(i), nodes.get(i-1).getToSection());
        }

        genericTree = (ViewObjectResponse<?>)testCtrl.getLawTree(CMA.name(), null, "R1", null, true);
        tree = ((LawTreeView) genericTree.getResult());
        nodes = tree.getDocuments().getDocuments().getItems();
        for (LawNodeView node : nodes)
            assertFalse(node.getLocationId().matches("(J|R2).*"));
        assertTrue(tree.getDocuments().getText().matches("RULE I\\\\n.*SPEAKER\\\\n.*"));

        genericTree = (ViewObjectResponse<?>)testCtrl.getLawTree(CMS.name(), null, null, 1, true);
        tree = ((LawTreeView) genericTree.getResult());
        nodes = tree.getDocuments().getDocuments().getItems();
        for (LawNodeView node : nodes)
            assertNotEquals(node.getDocType(), LawDocumentType.SECTION.name());
    }

    @Test
    public void getLawDocumentTest() {
        loadTestData(true, ETP.name());
        ViewObjectResponse<?> genericDocument = (ViewObjectResponse<?>)testCtrl.getLawDocument(ETP.name(), "2", null, null);
        LawDocWithRefsView doc = ((LawDocWithRefsView) genericDocument.getResult());
        assertEquals(1, doc.getParentLocationIds().size());
        assertEquals("1974", doc.getParentLocationIds().get(0));
        assertEquals("1", doc.getPrevSibling().getLocationId());
        assertEquals("3", doc.getNextSibling().getLocationId());
    }

    @Test
    public void getLawDocumentWithRefTreeDateTest() {
        loadTestData(true, ABC.name());
        loadTestData(false, TEST_UPDATE_FILES);
        String initialDate = "2014-09-22";
        String[] locIds = {"A1", "4", "5", "A2", "6", "7"};
        for (String locId : locIds) {
            ViewObjectResponse<?> genericDocument = (ViewObjectResponse<?>)testCtrl.getLawDocument(ABC.name(), locId, null, initialDate);
            LawDocWithRefsView doc = ((LawDocWithRefsView) genericDocument.getResult());
            assertNotNull(doc.getParents());
        }
    }

    @Test
    public void getRepealedLawsTest() {
        loadTestData(true, ABC.name());
        loadTestData(false, TEST_UPDATE_FILES);

        // The update files repeal one ABC section on each of these days.
        LocalDate first = LocalDate.of(2014, 9, 23);
        LocalDate second = first.plusDays(1);
        LocalDate third = first.plusDays(2);
        BiMap<LocalDate, String> dateToLocId = HashBiMap.create();
        dateToLocId.put(first, "4");
        dateToLocId.put(second, "5");
        dateToLocId.put(third, "6");

        testRepealedResult(null, null, dateToLocId, first, second, third);
        testRepealedResult("", "", dateToLocId, first, second, third);
        testRepealedResult("2014-09-23", "2014-09-26", dateToLocId, first, second, third);
        // fromDate is included, toDate is excluded.
        testRepealedResult("2014-09-24", "2014-09-25", dateToLocId, second);
        testRepealedResult("2014-09-24", "2014-09-24", dateToLocId);
        testRepealedResult("2014-09-24", null, dateToLocId, second, third);
        testRepealedResult(null, "2014-09-24", dateToLocId, first);
    }

    @Test
    public void getRepealedLawsOrderTest() {
        loadTestData(true, ABC.name(), EHC.name());
        loadTestData(false, TEST_UPDATE_FILES);
        // Repeals documents in both laws on one day, listed out of order.
        loadTestData(false, "20140926");

        LocalDate lastDay = LocalDate.of(2014, 9, 26);
        List<RepealedItem> expected = List.of(
                new RepealedItem(LocalDate.of(2014, 9, 23), "ABC", "4", lastDay),
                new RepealedItem(LocalDate.of(2014, 9, 24), "ABC", "5", lastDay),
                new RepealedItem(LocalDate.of(2014, 9, 25), "ABC", "6", lastDay),
                // Same-day repeals by lawId, then locationId in code-point order, where "-" sorts before digits.
                new RepealedItem(lastDay, "ABC", "-CH3-B", lastDay),
                new RepealedItem(lastDay, "ABC", "7", lastDay),
                new RepealedItem(lastDay, "ABC", "A2", lastDay),
                new RepealedItem(lastDay, "EHC", "1", lastDay),
                new RepealedItem(lastDay, "EHC", "2", lastDay));

        assertEquals(expected, getRepealedItems(null, null));
        assertEquals(expected.subList(2, 8), getRepealedItems("2014-09-25", "2014-09-27"));
    }

    @Test
    public void getRepealedLawsPagesAfterDateFilterTest() {
        loadTestData(true, ABC.name(), EHC.name());
        loadTestData(false, TEST_UPDATE_FILES);
        loadTestData(false, "20140926");
        List<RepealedItem> inRange = getRepealedItems("2014-09-25", "2014-09-27");
        assertEquals(6, inRange.size());

        addParam("limit", "2");
        addParam("offset", "3");
        ListViewResponse<RepealedLawDocIdView> page = testCtrl.getRepealedLaws("2014-09-25", "2014-09-27", testRequest);
        assertEquals(inRange.subList(2, 4), repealedItems(page));
        assertEquals(6, page.getTotal());
        assertEquals(3, page.getOffsetStart());
        assertEquals(4, page.getOffsetEnd());
        assertEquals(2, page.getLimit());
    }

    @Test
    public void getRepealedLawsTwoVersionsInOneTreeTest() {
        loadTestData(true, ABC.name());
        loadTestData(false, TEST_UPDATE_FILES);
        // The law_tree key allows two versions of a document in one tree, though the processors never write that.
        // Add a newer version of ABC6, repealed a day earlier, to the tree that repealed ABC6.
        jdbcTemplate.update("""
                INSERT INTO master.law_document (document_id, published_date, law_id, location_id, document_type,
                                                 document_type_id, text, title, law_file_name, dummy)
                SELECT document_id, DATE '2014-09-24', law_id, location_id, document_type,
                       document_type_id, text, title, law_file_name, dummy
                FROM master.law_document
                WHERE document_id = 'ABC6'""");
        jdbcTemplate.update("""
                INSERT INTO master.law_tree (law_id, published_date, doc_id, doc_published_date, parent_doc_id,
                                             parent_doc_published_date, is_root, sequence_no, law_file, repealed_date)
                SELECT law_id, published_date, doc_id, DATE '2014-09-24', parent_doc_id,
                       parent_doc_published_date, is_root, sequence_no, law_file, DATE '2014-09-24'
                FROM master.law_tree
                WHERE doc_id = 'ABC6' AND published_date = DATE '2014-09-25'""");

        // The newer version decides ABC6's repealedDate.
        LocalDate lastTree = LocalDate.of(2014, 9, 25);
        assertEquals(List.of(
                        new RepealedItem(LocalDate.of(2014, 9, 23), "ABC", "4", lastTree),
                        new RepealedItem(LocalDate.of(2014, 9, 24), "ABC", "5", lastTree),
                        new RepealedItem(LocalDate.of(2014, 9, 24), "ABC", "6", lastTree)),
                getRepealedItems(null, null));
    }

    private record RepealedItem(LocalDate repealedDate, String lawId, String locationId, LocalDate publishedDate) {}

    private List<RepealedItem> getRepealedItems(String from, String to) {
        return repealedItems(testCtrl.getRepealedLaws(from, to, testRequest));
    }

    private static List<RepealedItem> repealedItems(ListViewResponse<RepealedLawDocIdView> response) {
        return response.getResult().getItems().stream()
                .map(v -> new RepealedItem(v.getRepealedDate(), v.getLawId(), v.getLocationId(), v.getPublishedDate()))
                .toList();
    }

    private void testRepealedResult(String from, String to, BiMap<LocalDate, String> dateToLocId,
                                    LocalDate... expectedDates) {
        LocalDate expectedPublishDate = Collections.max(dateToLocId.keySet());
        List<RepealedLawDocIdView> repealedLaws =
                testCtrl.getRepealedLaws(from, to, testRequest).getResult().getItems();
        String range = "[" + from + ", " + to + ")";
        assertEquals(range, Set.of(expectedDates),
                repealedLaws.stream().map(RepealedLawDocIdView::getRepealedDate).collect(Collectors.toSet()));
        assertEquals(range, expectedDates.length, repealedLaws.size());
        for (RepealedLawDocIdView curr : repealedLaws) {
            assertEquals(ABC.name(), curr.getLawId());
            assertEquals(dateToLocId.get(curr.getRepealedDate()), curr.getLocationId());
            assertEquals(expectedPublishDate, curr.getPublishedDate());
        }
    }

    @Test
    public void handleLawTreeNotFoundExTest() {
        String badLawId = "XXX";
        String date = "2020-06-28";
        try {
            testCtrl.getLawTree(badLawId, date, null, null, false);
        }
        catch (LawTreeNotFoundEx ex) {
            ViewObjectErrorResponse response = (ViewObjectErrorResponse) testCtrl.handleLawTreeNotFoundEx(ex);
            assertEquals(ErrorCode.LAW_TREE_NOT_FOUND.getCode(), response.getErrorCode());
            LawIdQueryView view = (LawIdQueryView) response.getErrorData();
            assertEquals(badLawId, view.getLawId());
            assertEquals(date, view.getEndDate());
        }
    }

    @Test
    public void handleLawDocNotFoundExTes() {
        String lawId = ABC.name();
        loadTestData(true, lawId);
        String badDocId = lawId + "0";
        String date = "2020-06-30";
        try {
            testCtrl.getLawDocument(badDocId.substring(0, 3), badDocId.substring(3), date, null);
        }
        catch (LawDocumentNotFoundEx ex) {
            ViewObjectErrorResponse response = (ViewObjectErrorResponse) testCtrl.handleLawDocNotFoundEx(ex);
            assertEquals(ErrorCode.LAW_DOC_NOT_FOUND.getCode(), response.getErrorCode());
            LawDocQueryView view = (LawDocQueryView) response.getErrorData();
            assertEquals(badDocId, view.getLawDocId());
            assertEquals(date, view.getEndDate());
        }
    }
}
