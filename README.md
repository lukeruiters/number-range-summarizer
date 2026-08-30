# Number Range Summarizer

An implementation of the `NumberRangeSummarizer` interface. It takes a comma-delimited string of
integers and collapses sequential runs into ranges.

## Example

```
Input:  "1,3,6,7,8,12,13,14,15,21,22,23,24,31"
Output: "1, 3, 6-8, 12-15, 21-24, 31"
```

## Running it

```bash
./mvnw test          # Windows: .\mvnw test
```

The project includes the Maven Wrapper, so you don't need Maven installed. The wrapper downloads
what it needs on first run. The build targets Java 8 via `maven.compiler.release`, so the output
runs on a Java 8 runtime, though it compiles on anything newer.

19 tests, all passing.

## Assumptions

The javadoc gives one example and leaves everything else open. I decided each of the cases below
and wrote a test for it.

1. **Order is preserved and only adjacent runs are grouped.** I don't sort or de-duplicate on the
   caller's behalf, because both throw away information the caller might have meant. So `[3, 1, 2]`
   summarizes to `"3, 1-2"`, and `[1, 1, 2]` to `"1, 1-2"`.
   *Tests: `summarize_unsortedCollection_preservesOrderGroupsAdjacentRuns`,
   `summarize_duplicateElements_keptAdjacent`*

2. **A run of exactly two is written as a range.** `"1,2"` becomes `"1-2"`. Every run in the javadoc
   example is three or more, so this case is genuinely undefined. I chose the dash so the rule stays
   simple: two or more consecutive numbers form a range, with no exceptions to remember.
   *Test: `collectAndSummarize_twoConsecutiveNumbers_returnsRangeWithDash`*

3. **Negative numbers are bracketed.** `"-3,-2,-1"` becomes `"(-3)-(-1)"`, a lone negative prints as
   `(-5)`, and a range crossing zero prints as `(-1)-1`. This is syntax I invented, and the honest
   alternative is plain `-3--1`. A parser has no trouble with that, but a person does, and a range
   spanning zero comes out as `-1-1`, which is worse. Brackets apply per number, not per range.
   *Tests: `collectAndSummarize_negativeRange_bracketNegativeNumbers`,
   `collectAndSummarize_singleNegativeNumber_bracketsAround`,
   `collectAndSummarize_rangeSpanningZero_bracketsOnlyNegativeNumber`*

4. **Formatting noise is cleaned rather than rejected.** Whitespace around tokens is trimmed, and
   empty tokens from a double or trailing comma are ignored. These are typing accidents, not corrupt
   data, and rejecting them would be pedantic.
   *Tests: `collect_whitespaceAroundTokens_returnsTrimNumbers`, `collect_emptyElement_isIgnored`,
   `collect_trailingComma_isIgnored`*

5. **Input with nothing usable in it is rejected** with `IllegalArgumentException`: an empty string,
   whitespace only, or something that cleans away to nothing like `","`. A caller asking me to
   summarize nothing has made a mistake, and saying so is more useful than returning `""`.
   *Tests: `collect_emptyInput_throwsIllegalArgumentException`,
   `collect_whitespaceInput_throwsIllegalArgumentException`,
   `collect_onlyEmptyElements_throwsIllegalArgumentException`*

6. **An unparseable token propagates `NumberFormatException`** from `Integer.parseInt`, unwrapped.
   That exception is already specific and already names the offending token. Wrapping it would only
   bury the detail.
   *Test: `collect_nonNumericElement_throwsNumberFormatException`*

7. **Anything null throws `NullPointerException`** with a message: a null input string, a null
   collection, or a null element inside one. I reject null elements rather than skipping them,
   since dropping them quietly is invisible data loss.
   *Tests: `collect_nullInput_throwsNullPointerException`,
   `summarize_nullCollection_throwsNullPointerException`,
   `summarize_nullElementsInCollection_throwsNullPointerException`*

8. **An empty collection is valid input to `summarizeCollection` and returns `""`.** This looks
   inconsistent with assumption 5 until you notice the two methods have separate contracts.
   `collect` never produces an empty collection, but `summarizeCollection` can be called directly by
   someone who already holds numbers, so it handles the empty case instead of throwing.
   *Test: `summarize_emptyCollection_returnsEmptyString`*

9. **`collect` returns an unmodifiable collection.** Its result is data to read and pass along, not
   a buffer to mutate. Handing back the backing list would let a caller corrupt it.

## Design

The two interface methods stay independent of each other. `collect` turns text into numbers and
`summarizeCollection` turns numbers into a summary, so a caller who already has numbers, from a
database or a calculation, skips parsing entirely. That split is the interesting part of the
interface, and I tried not to undo it.

Inside the implementation there are three jobs. Parsing and validation belong to `collect`.
Grouping belongs to `summarizeCollection`, which walks the numbers once and records each run of
consecutive values. Formatting belongs to `Range`, a private immutable value type holding one run's
endpoints. `Range` is the only code that knows about the dash and the brackets, and the single
`Collectors.joining(", ")` call is the only code that knows about the separator. Grouping never
touches formatting, so changing the output format means editing one small class.

On Java 8: I used it where it made the code clearer, not everywhere it would fit. A stream reads
well for parsing, since each token is transformed on its own. Grouping is stateful, because whether
a number extends a run depends on the number before it, and that is exactly what streams handle
badly. So grouping is an ordinary loop.

## Complexity

Both methods run in O(n) time and O(n) space, where n is the number of tokens in the input or
elements in the collection. `collect` makes one pass to parse. `summarizeCollection` makes one pass
to group, then one more over the runs (at most n of them) to render. Nothing is sorted, which falls
out of assumption 1 rather than being an optimization.
