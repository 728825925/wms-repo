package com.yueshu.core.util;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 通用树结构工具类
 *
 * @param <T> 节点数据类型
 * @param <K> 节点ID类型
 */
public class TreeUtils<T, K> {
    private final Function<T, K> idGetter;          // 获取节点ID的方法
    private final Function<T, K> parentIdGetter;    // 获取父节点ID的方法
    private final Function<T, List<T>> childrenSetter; // 设置子节点的方法
    private final Function<T, List<T>> childrenGetter; // 获取子节点的方法

    /**
     * 构造函数
     *
     * @param idGetter       获取节点ID的函数
     * @param parentIdGetter 获取父节点ID的函数
     * @param childrenSetter 设置子节点的函数
     */
    public TreeUtils(Function<T, K> idGetter, Function<T, K> parentIdGetter, Function<T, List<T>> childrenSetter, Function<T, List<T>> childrenGetter) {
        this.idGetter = idGetter;
        this.parentIdGetter = parentIdGetter;
        this.childrenSetter = childrenSetter;
        this.childrenGetter = childrenGetter;
    }

    public static <T> Function<T, List<T>> defaultChildrenSetter(Function<T, List<T>> getter, BiConsumer<T, List<T>> setter) {
        return node -> {
            List<T> children = getter.apply(node);
            if (children == null) {
                children = new ArrayList<>();
                setter.accept(node, children);
            }
            return children;
        };
    }
    /**
     * 构建树结构
     *
     * @param nodes 所有节点列表
     * @return 构建好的树结构根节点列表
     */
    public List<T> buildTree(List<T> nodes) {
        List<T> roots = new ArrayList<>();
        Map<K, T> nodeMap = new HashMap<>();

        // 第一遍遍历：将所有节点存入map
        for (T node : nodes) {
            K id = idGetter.apply(node);
            nodeMap.put(id, node);
        }

        // 第二遍遍历：建立父子关系
        for (T node : nodes) {
            K parentId = parentIdGetter.apply(node);
            if (parentId == null || !nodeMap.containsKey(parentId)) {
                // 没有父节点或父节点不存在，视为根节点
                roots.add(node);
            } else {
                // 找到父节点并添加到父节点的子节点列表
                T parent = nodeMap.get(parentId);
                List<T> children = childrenSetter.apply(parent);
                if (children == null) {
                    children = new ArrayList<>();
                    childrenSetter.apply(parent).addAll(children);
                }
                children.add(node);
            }
        }

        return roots;
    }

    /**
     * 查找树中符合条件的节点
     *
     * @param root     树的根节点
     * @param matcher  节点匹配条件
     * @return 匹配的节点列表
     */
    public List<T> findNodes(T root, Predicate<T> matcher) {
        List<T> result = new ArrayList<>();
        traverse(root, node -> {
            if (matcher.test(node)) {
                result.add(node);
            }
        });
        return result;
    }

    /**
     * 查找树中第一个符合条件的节点
     *
     * @param root     树的根节点
     * @param matcher  节点匹配条件
     * @return 匹配的节点，未找到返回null
     */
    public T findFirstNode(T root, Predicate<T> matcher) {
        Queue<T> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            T node = queue.poll();
            if (matcher.test(node)) {
                return node;
            }

            List<T> children = childrenSetter.apply(node);
            if (children != null) {
                queue.addAll(children);
            }
        }

        return null;
    }

    /**
     * 遍历树（深度优先）
     *
     * @param root     树的根节点
     * @param consumer 对每个节点的操作
     */
    public void traverse(T root, Consumer<T> consumer) {
        if (root == null) {
            return;
        }

        consumer.accept(root);

        List<T> children = childrenSetter.apply(root);
        if (children != null) {
            for (T child : children) {
                traverse(child, consumer);
            }
        }
    }

    /**
     * 遍历树（广度优先）
     *
     * @param root     树的根节点
     * @param consumer 对每个节点的操作
     */
    public void traverseBFS(T root, Consumer<T> consumer) {
        if (root == null) {
            return;
        }

        Queue<T> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            T node = queue.poll();
            consumer.accept(node);

            List<T> children = childrenSetter.apply(node);
            if (children != null) {
                queue.addAll(children);
            }
        }
    }

    /**
     * 获取树的最大深度
     *
     * @param root 树的根节点
     * @return 树的最大深度
     */
    public int getMaxDepth(T root) {
        if (root == null) {
            return 0;
        }

        int maxDepth = 0;
        List<T> children = childrenSetter.apply(root);
        if (children != null) {
            for (T child : children) {
                maxDepth = Math.max(maxDepth, getMaxDepth(child));
            }
        }

        return maxDepth + 1;
    }

    /**
     * 获取节点的所有父节点路径
     *
     * @param nodeMap 所有节点的映射表
     * @param node    当前节点
     * @return 从根节点到当前节点的父节点路径
     */
    public List<T> getParentPath(Map<K, T> nodeMap, T node) {
        List<T> path = new ArrayList<>();
        K parentId = parentIdGetter.apply(node);

        while (parentId != null && nodeMap.containsKey(parentId)) {
            T parent = nodeMap.get(parentId);
            path.add(0, parent);
            parentId = parentIdGetter.apply(parent);
        }

        return path;
    }

    /**
     * 展平树结构为列表
     *
     * @param root 树的根节点
     * @return 包含所有节点的列表
     */
    public List<T> flattenTree(T root) {
        List<T> result = new ArrayList<>();
        traverse(root, result::add);
        return result;
    }

    /**
     * 传入任意节点 根据树来设置节点的children
     * @return
     */
    /**
     * 给 nodes 设置完整的子节点结构，从 tree 中递归查找
     *
     * @param nodes 要设置子节点的节点列表
     * @param tree  完整的树结构
     * @return 设置完子节点的 nodes
     */
    public List<T> setNodeChildrenByTree(List<T> nodes, List<T> tree) {
        for (T node : nodes) {
            K id = idGetter.apply(node);
            List<T> children = findChildrenInTree(id, tree);
            childrenSetter.apply(node).addAll(children);
        }
        return nodes;
    }

    /**
     * 从完整树中递归查找指定 id 的节点的子节点
     *
     * @param id   要查找的节点ID
     * @param tree 完整的树结构
     * @return 查找到的子节点列表（如果没有找到则返回空列表）
     */
    private List<T> findChildrenInTree(K id, List<T> tree) {
        for (T node : tree) {
            K currentId = idGetter.apply(node);
            if (id.equals(currentId)) {
                return childrenSetter.apply(node); // 找到节点，返回其 children
            }

            // 递归查找子节点
            List<T> children = childrenSetter.apply(node);
            if (children != null && !children.isEmpty()) {
                List<T> result = findChildrenInTree(id, children);
                if (result != null && !result.isEmpty()) {
                    return result;
                }
            }
        }
        return Collections.emptyList(); // 没有找到
    }
}