package com.leclowndu93150.thaumaturge.platform.neoforge.common.util;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/** Unordered input-to-test matching (bipartite matching), as NeoForge's RecipeMatcher. */
public final class RecipeMatcher {
    private RecipeMatcher() {}

    /**
     * @return for each input, the index of the test it satisfies, or {@code null} if no complete one-to-one matching
     *         of inputs and tests exists
     */
    public static <T> int @Nullable [] findMatches(List<T> inputs, List<? extends Predicate<T>> tests) {
        int count = inputs.size();
        if (count != tests.size()) {
            return null;
        }
        boolean[][] fits = new boolean[count][count];
        for (int i = 0; i < count; i++) {
            for (int t = 0; t < count; t++) {
                fits[i][t] = tests.get(t).test(inputs.get(i));
            }
        }
        int[] testOwner = new int[count];
        Arrays.fill(testOwner, -1);
        for (int i = 0; i < count; i++) {
            if (!augment(i, fits, testOwner, new boolean[count])) {
                return null;
            }
        }
        int[] result = new int[count];
        for (int t = 0; t < count; t++) {
            result[testOwner[t]] = t;
        }
        return result;
    }

    private static boolean augment(int input, boolean[][] fits, int[] testOwner, boolean[] visited) {
        for (int t = 0; t < testOwner.length; t++) {
            if (fits[input][t] && !visited[t]) {
                visited[t] = true;
                if (testOwner[t] < 0 || augment(testOwner[t], fits, testOwner, visited)) {
                    testOwner[t] = input;
                    return true;
                }
            }
        }
        return false;
    }
}
