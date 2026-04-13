package com.yueshu.core.util;

import java.util.*;
import java.util.function.Function;

public class TreeUtils {
    public static <T, ID> List<T> buildTree(List<T> list,
                                            Function<T, ID> idGetter,
                                            Function<T, ID> parentIdGetter,
                                            Function<T, List<T>> childrenGetter) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        Map<ID, T> nodeMap = new HashMap<>();
        for (T node : list) {
            nodeMap.put(idGetter.apply(node), node);
        }

        List<T> roots = new ArrayList<>();

        for (T node : list) {
            ID parentId = parentIdGetter.apply(node);
            if (isRoot(parentId)) {
                roots.add(node);
            } else {
                T parent = nodeMap.get(parentId);
                if (parent != null) {
                    childrenGetter.apply(parent).add(node);
                }
            }
        }

        return roots;
    }

    private static boolean isRoot(Object parentId) {
        if (parentId == null) return true;
        if (parentId instanceof String) {
            String str = (String) parentId;
            return str.isEmpty() || "0".equals(str) || "root".equals(str);
        }
        if (parentId instanceof Number) {
            Number num = (Number) parentId;
            return num.longValue() == 0L;
        }
        return false;
    }
}
