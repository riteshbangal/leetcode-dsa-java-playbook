class CloneGraph {
    // Node is supplied by LeetCode.
    public Node cloneGraph(Node node) {
        // TODO: Use BFS and an original-to-clone map to copy nodes and connections.
        throw new UnsupportedOperationException("Implementation pending");
    }

    // Standalone equivalent of the LeetCode-provided node.
    static class Node {
        public int val;
        public java.util.List<Node> neighbors;

        Node(int val) {
            this.val = val;
            this.neighbors = new java.util.ArrayList<>();
        }
    }
}
