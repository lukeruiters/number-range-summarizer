package numberrangesummarizer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberRangeSummarizerTest {

    @Test
    void collectAndSummarize_Sample_returnsDocumentedOutput(){
        NumberRangeSummarizer summarizer = new NumberRangeSummarizerImpl();

        String result = summarizer.summarizeCollection(summarizer.collect("1,3,6,7,8,12,13,14,15,21,22,23,24,31"));
        assertEquals("1, 3, 6-8, 12-15, 21-24, 31", result);
    }
}
