package com.example.taskmanager.service.somelogic;

import java.util.Map;
import java.util.Set;

public class TaskStatusTransitionRules {



    private static final Map<Integer, Set<Integer>> Allowed_transition = Map.of(
            1, Set.of(2),
            2, Set.of(3, 7),
            3, Set.of(4),
            4, Set.of(5, 6),
            5, Set.of(3, 7),
            6, Set.of(),
            7, Set.of()
    );

    public static boolean isTransitionAllowed(int currentStatusId, int newtStatusId) {
        return Allowed_transition.getOrDefault(currentStatusId, Set.of())
                .contains(newtStatusId);

    }
}
