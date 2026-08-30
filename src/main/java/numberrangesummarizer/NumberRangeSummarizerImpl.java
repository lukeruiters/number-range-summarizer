package numberrangesummarizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

public class NumberRangeSummarizerImpl implements NumberRangeSummarizer {

    @Override
    public Collection<Integer> collect(String input) {
        List<Integer> collectedList = Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(element -> !element.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return Collections.unmodifiableList(collectedList);
    }

    @Override
    public String summarizeCollection(Collection<Integer> input) {
        List<Range> runs = new ArrayList<>();

        Iterator<Integer> iterator = input.iterator();
        if (!iterator.hasNext()){
            return "";
        }

        int start = iterator.next();
        int last = start;

        while (iterator.hasNext()){
            int number = iterator.next();

            if (number == last + 1) {
                last = number;
            }
            else{
                runs.add(new Range(start, last));
                start = number;
                last = number;
            }
        }

        runs.add(new Range(start, last));

        return runs.stream()
                .map(Range::toString)
                .collect(Collectors.joining(", "));
    }

    private static final class Range{
        private final int start;
        private final int end;

        private Range(int start, int end){
            this.start = start;
            this.end = end;
        }

        @Override
        public String toString(){
            if (start == end) {
                return String.valueOf(start);
            }
            else{
                return start + "-" + end;
            }
        }
    }
}
