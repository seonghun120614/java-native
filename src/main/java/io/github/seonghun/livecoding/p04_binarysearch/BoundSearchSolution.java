package io.github.seonghun.livecoding.p04_binarysearch;

public class BoundSearchSolution implements BoundSearch {

    // [1, 2, 2, 2, 3] 생각
    // lowerBound: a[i] >= target=2 인 가장 작은 인덱스 i.
    @Override
    public int lowerBound(int[] a, int target) {
        int start = 0, end = a.length;

        while ( start < end ) {
            int mid = start + (end - start) / 2;

            if (target < a[mid]) { // 포함
                end = mid;
            } else if (target == a[mid]) { // 포함
                end = mid;
            } else { // 미포함
                start = mid + 1;
            }
        }

        return end;
    }

    // [1, 2, 2, 2, 3] 생각
    // lowerBound: a[i] > target=2 인 가장 작은 인덱스 i.
    @Override
    public int upperBound(int[] a, int target) {
        int start = 0, end = a.length;

        while ( start < end ) {
            int mid = start + (end - start) / 2;

            if (target < a[mid]) { // 포함
                end = mid;
            } else if (target == a[mid]) { // 미포함
                start = mid+1;
            } else { // 미포함, target > a[mid]
                start = mid+1;
            }
        }

        return end;
    }

    @Override
    public int count(int[] a, int target) {
        return upperBound(a, target) - lowerBound(a, target);
    }
}
