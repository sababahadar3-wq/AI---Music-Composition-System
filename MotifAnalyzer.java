import java.util.*;

public class MotifAnalyzer {

    static class State {
        int length = 0;
        int link = -1;
        int firstPos = -1;
        int occurrences = 0;

        HashMap<Integer, Integer> next = new HashMap<>();
    }

    public static String analyze(int[] notes) {

        ArrayList<State> states = new ArrayList<>();

        State start = new State();
        states.add(start);

        int last = 0;

        for (int pos = 0; pos < notes.length; pos++) {

            int current = states.size();

            State cur = new State();
            cur.length = states.get(last).length + 1;
            cur.firstPos = pos;
            cur.occurrences = 1;

            states.add(cur);

            int p = last;

            while (p != -1 &&
                   !states.get(p).next.containsKey(notes[pos])) {

                states.get(p).next.put(notes[pos], current);
                p = states.get(p).link;
            }

            if (p == -1) {
                states.get(current).link = 0;

            } else {

                int q = states.get(p).next.get(notes[pos]);

                if (states.get(p).length + 1 ==
                    states.get(q).length) {

                    states.get(current).link = q;

                } else {

                    int clone = states.size();

                    State cloneState = new State();
                    cloneState.length =
                        states.get(p).length + 1;

                    cloneState.link = states.get(q).link;
                    cloneState.firstPos =
                        states.get(q).firstPos;

                    cloneState.next =
                        new HashMap<>(states.get(q).next);

                    states.add(cloneState);

                    while (p != -1 &&
                           states.get(p).next.getOrDefault(
                               notes[pos], -1) == q) {

                        states.get(p).next.put(notes[pos], clone);
                        p = states.get(p).link;
                    }

                    states.get(q).link = clone;
                    states.get(current).link = clone;
                }
            }

            last = current;
        }

        // Sort states by length
        Integer[] order = new Integer[states.size()];

        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }

        Arrays.sort(order,
            (a, b) -> Integer.compare(
                states.get(b).length,
                states.get(a).length
            )
        );

        // Calculate occurrence counts
        for (int v : order) {
            int parent = states.get(v).link;

            if (parent != -1) {
                states.get(parent).occurrences +=
                    states.get(v).occurrences;
            }
        }

        // Find repeated motifs
        Set<String> motifs = new LinkedHashSet<>();

        for (int i = 1; i < states.size(); i++) {

            State s = states.get(i);

            if (s.occurrences >= 2 && s.length >= 2) {

                int startIndex =
                    s.firstPos - s.length + 1;

                StringBuilder motif = new StringBuilder();

                for (int j = startIndex;
                     j <= s.firstPos; j++) {

                    motif.append(notes[j]).append(" ");
                }

                motifs.add(motif.toString().trim());
            }
        }

        if (motifs.isEmpty()) {
            return "No repeated motifs found.";
        }

        StringBuilder result = new StringBuilder();

        result.append("REPEATED MUSICAL MOTIFS\n\n");

        for (String motif : motifs) {
            result.append(motif).append("\n");
        }

        return result.toString();
    }
}