public class SegmentTree {

    int[] treeMin;
    int[] treeMax;
    int[] lazy;
    int n;

    public SegmentTree(int[] arr) {
        n = arr.length;

        treeMin = new int[4 * n];
        treeMax = new int[4 * n];
        lazy = new int[4 * n];

        build(arr, 1, 0, n - 1);
    }

    // Build Segment Tree
    void build(int[] arr, int node, int start, int end) {

        if (start == end) {
            treeMin[node] = arr[start];
            treeMax[node] = arr[start];
            return;
        }

        int mid = (start + end) / 2;

        build(arr, node * 2, start, mid);
        build(arr, node * 2 + 1, mid + 1, end);

        treeMin[node] = Math.min(
            treeMin[node * 2],
            treeMin[node * 2 + 1]
        );

        treeMax[node] = Math.max(
            treeMax[node * 2],
            treeMax[node * 2 + 1]
        );
    }

    // Apply pending updates
    void push(int node) {

        if (lazy[node] != 0) {

            int value = lazy[node];

            treeMin[node * 2] += value;
            treeMax[node * 2] += value;
            lazy[node * 2] += value;

            treeMin[node * 2 + 1] += value;
            treeMax[node * 2 + 1] += value;
            lazy[node * 2 + 1] += value;

            lazy[node] = 0;
        }
    }

    // Range Transposition
    void update(int node, int start, int end,
                int left, int right, int value) {

        if (right < start || end < left) {
            return;
        }

        if (left <= start && end <= right) {

            treeMin[node] += value;
            treeMax[node] += value;
            lazy[node] += value;
            return;
        }

        push(node);

        int mid = (start + end) / 2;

        update(node * 2, start, mid,
               left, right, value);

        update(node * 2 + 1, mid + 1, end,
               left, right, value);

        treeMin[node] = Math.min(
            treeMin[node * 2],
            treeMin[node * 2 + 1]
        );

        treeMax[node] = Math.max(
            treeMax[node * 2],
            treeMax[node * 2 + 1]
        );
    }

    public void transpose(int left, int right, int value) {
        if (left < 0 || right >= n || left > right) {
            throw new IllegalArgumentException("Invalid range");
        }

        update(1, 0, n - 1, left, right, value);
    }

    // Query minimum pitch
    int queryMin(int node, int start, int end,
                 int left, int right) {

        if (right < start || end < left) {
            return Integer.MAX_VALUE;
        }

        if (left <= start && end <= right) {
            return treeMin[node];
        }

        push(node);

        int mid = (start + end) / 2;

        return Math.min(
            queryMin(node * 2, start, mid, left, right),
            queryMin(node * 2 + 1, mid + 1, end, left, right)
        );
    }

    // Query maximum pitch
    int queryMax(int node, int start, int end,
                 int left, int right) {

        if (right < start || end < left) {
            return Integer.MIN_VALUE;
        }

        if (left <= start && end <= right) {
            return treeMax[node];
        }

        push(node);

        int mid = (start + end) / 2;

        return Math.max(
            queryMax(node * 2, start, mid, left, right),
            queryMax(node * 2 + 1, mid + 1, end, left, right)
        );
    }

    public int getMin(int left, int right) {
        checkRange(left, right);
        return queryMin(1, 0, n - 1, left, right);
    }

    public int getMax(int left, int right) {
        checkRange(left, right);
        return queryMax(1, 0, n - 1, left, right);
    }

    void checkRange(int left, int right) {
        if (left < 0 || right >= n || left > right) {
            throw new IllegalArgumentException("Invalid range");
        }
    }
}
