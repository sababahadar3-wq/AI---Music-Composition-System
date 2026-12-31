import java.util.*;

public class MusicComposer {

    public static int[] generate(int[] notes) {

        if (notes == null || notes.length < 2) {
            throw new IllegalArgumentException(
                "Enter at least two melody notes."
            );
        }

        // Find the most repeated motif
        String bestMotif = "";
        int bestLength = 0;
        int bestCount = 1;

        for (int len = 2; len <= Math.min(4, notes.length / 2); len++) {

            HashMap<String, Integer> frequency = new HashMap<>();

            for (int i = 0; i <= notes.length - len; i++) {

                StringBuilder key = new StringBuilder();

                for (int j = i; j < i + len; j++) {
                    key.append(notes[j]).append(",");
                }

                String motif = key.toString();

                frequency.put(
                    motif,
                    frequency.getOrDefault(motif, 0) + 1
                );

                int count = frequency.get(motif);

                if (count >= 2 &&
                    (count > bestCount ||
                    (count == bestCount && len > bestLength))) {

                    bestCount = count;
                    bestLength = len;
                    bestMotif = motif;
                }
            }
        }

        // If no repeated motif exists, use first notes
        if (bestLength == 0) {
            bestLength = Math.min(4, notes.length);
            bestMotif = "";

            for (int i = 0; i < bestLength; i++) {
                bestMotif += notes[i] + ",";
            }
        }

        String[] parts = bestMotif.split(",");
        int[] melody = new int[parts.length * 2];

        int shift = 2;
        int maxPitch = 0;

        for (String part : parts) {
            maxPitch = Math.max(maxPitch, Integer.parseInt(part));
        }

        if (maxPitch + shift > 127) {
            shift = -2;
        }

        // Original motif
        for (int i = 0; i < parts.length; i++) {
            melody[i] = Integer.parseInt(parts[i]);
        }

        // Slightly varied second motif
        for (int i = 0; i < parts.length; i++) {
            melody[parts.length + i] =
                Integer.parseInt(parts[i]) + shift;
        }

        return melody;
    }
}