package numberrangesummarizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class NumberRangeSummarizerImpl implements NumberRangeSummarizer {

    @Override
    public Collection<Integer> collect(String input) {

        Objects.requireNonNull(input, "Input must not be null");
        if (input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input must contain at least one number");
        }

        List<Integer> collectedList = Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(element -> !element.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        if (collectedList.isEmpty()) {
            throw new IllegalArgumentException("Input contained no numbers");
        }

        return Collections.unmodifiableList(collectedList);
    }

    @Override
    public String summarizeCollection(Collection<Integer> input) {

        Objects.requireNonNull(input, "Input collection must not be null");

        List<Range> runs = new ArrayList<>();

        Iterator<Integer> iterator = input.iterator();
        if (!iterator.hasNext()){
            return "";
        }

        int start = Objects.requireNonNull(iterator.next(),"Input collection must not contain null elements");
        int last = start;

        while (iterator.hasNext()){
            int number = Objects.requireNonNull(iterator.next(),"Input collection must not contain null elements");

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

        private static String render(int value){
            if (value < 0){
                return "(" + value + ")";
            }
            else{
                return String.valueOf(value);
            }
        }

        @Override
        public String toString(){
            if (start == end) {
                return render(start);
            }
            else{
                return render(start) + "-" + render(end);
            }
        }
    }
}
