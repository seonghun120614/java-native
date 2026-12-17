package io.github.seonghun.livecoding.p14_trie;

import java.util.ArrayList;
import java.util.List;

public class AutocompleteSolution implements Autocomplete {

    private static class Node {
        Node[] children = new Node[26];
        boolean isEnd;       // 여기서 끝나는 단어가 있는가
        int count;           // 이 노드 아래(자신 포함)에 저장된 서로 다른 단어 수
    }

    private final Node root = new Node();

    public AutocompleteSolution() {
    }

    @Override
    public void insert(String word) {
        if (contains(word)) return;              // 같은 단어는 한 번만 센다

        Node cur = root;
        cur.count++;
        for (int i = 0; i < word.length(); i++) {
            int idx = word.charAt(i) - 'a';
            if (cur.children[idx] == null) cur.children[idx] = new Node();
            cur = cur.children[idx];
            cur.count++;                         // 지나가는 모든 노드의 단어 수 증가
        }
        cur.isEnd = true;
    }

    @Override
    public boolean contains(String word) {
        Node node = find(word);
        return node != null && node.isEnd;
    }

    @Override
    public int countWithPrefix(String prefix) {
        Node node = find(prefix);
        return node == null ? 0 : node.count;
    }

    @Override
    public List<String> autocomplete(String prefix, int limit) {
        List<String> result = new ArrayList<>();
        Node start = find(prefix);
        if (start == null || limit <= 0) return result;

        collect(start, new StringBuilder(prefix), limit, result);
        return result;
    }

    // 사전순 DFS: 자기 자신 먼저, 그다음 a → z 순으로 자식
    private void collect(Node node, StringBuilder sb, int limit, List<String> result) {
        if (node.isEnd) result.add(sb.toString());
        for (int i = 0; i < 26 && result.size() < limit; i++) {
            Node child = node.children[i];
            if (child == null) continue;
            sb.append((char) ('a' + i));
            collect(child, sb, limit, result);
            sb.deleteCharAt(sb.length() - 1);    // 되돌리기
        }
    }

    private Node find(String s) {
        Node cur = root;
        for (int i = 0; i < s.length(); i++) {
            cur = cur.children[s.charAt(i) - 'a'];
            if (cur == null) return null;
        }
        return cur;
    }
}