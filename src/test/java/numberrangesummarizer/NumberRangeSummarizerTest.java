package numberrangesummarizer;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class NumberRangeSummarizerTest {

    private final NumberRangeSummarizer summarizer = new NumberRangeSummarizerImpl();

    @Test
    void collectAndSummarize_Sample_returnsDocumentedOutput(){

        String result = summarizer.summarizeCollection(summarizer.collect("1,3,6,7,8,12,13,14,15,21,22,23,24,31"));
        assertEquals("1, 3, 6-8, 12-15, 21-24, 31", result);
    }

    @Test
    void collect_whitespaceAroundTokens_returnsTrimNumbers(){
        assertIterableEquals(Arrays.asList(1, 2, 3), summarizer.collect("1, 2 ,3"));
    }

    @Test
    void collect_nonNumericElement_throwsNumberFormatException(){
        assertThrows(NumberFormatException.class, () -> summarizer.collect("1,a,3"));
    }

    @Test
    void summarize_duplicateElements_keptAdjacent() {
        assertEquals("1, 1-2", summarizer.summarizeCollection(Arrays.asList(1, 1, 2)));
    }

    @Test
    void collectAndSummarize_twoConsecutiveNumbers_returnsRangeWithDash() {
        assertEquals("1-2", summarizer.summarizeCollection(summarizer.collect("1,2")));
    }

    @Test
    void collect_emptyElement_isIgnored(){
        assertIterableEquals(Arrays.asList(1, 3), summarizer.collect("1,,3"));
    }

    @Test
    void collect_trailingComma_isIgnored(){
        assertIterableEquals(Arrays.asList(1, 2), summarizer.collect("1,2,"));
    }

    @Test
    void summarize_unsortedCollection_preservesOrderGroupsAdjacentRuns(){
        assertEquals("3, 1-2", summarizer.summarizeCollection(Arrays.asList(3, 1, 2)));
    }

    @Test
    void collectAndSummarize_singleNumber_returnsSingleNumber(){
        assertEquals("5", summarizer.summarizeCollection(summarizer.collect("5")));
    }

    @Test
    void summarize_emptyCollection_returnsEmptyString(){
        assertEquals("", summarizer.summarizeCollection(Collections.emptyList()));
    }

    @Test
    void collect_nullInput_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> summarizer.collect(null));
    }

    @Test
    void collect_emptyInput_throwsIllegalArgumentException(){
        assertThrows(IllegalArgumentException.class, () -> summarizer.collect(""));
    }

    @Test
    void collect_whitespaceInput_throwsIllegalArgumentException(){
        assertThrows(IllegalArgumentException.class, () -> summarizer.collect("   "));
    }

    @Test
    void collect_onlyEmptyElements_throwsIllegalArgumentException(){
        assertThrows(IllegalArgumentException.class, () -> summarizer.collect(","));
    }

    @Test
    void summarize_nullCollection_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> summarizer.summarizeCollection(null));
    }

    @Test
    void summarize_nullElementsInCollection_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> summarizer.summarizeCollection((Arrays.asList(1, null, 2))));
    }

    @Test
    void collectAndSummarize_negativeRange_bracketNegativeNumbers(){
        assertEquals("(-3)-(-1)", summarizer.summarizeCollection(summarizer.collect("-3,-2,-1")));
    }

    @Test
    void collectAndSummarize_singleNegativeNumber_bracketsAround(){
        assertEquals("(-5)", summarizer.summarizeCollection(summarizer.collect("-5")));
    }

    @Test
    void collectAndSummarize_rangeSpanningZero_bracketsOnlyNegativeNumber(){
        assertEquals("(-1)-1", summarizer.summarizeCollection(summarizer.collect("-1,0,1")));
    }
}
