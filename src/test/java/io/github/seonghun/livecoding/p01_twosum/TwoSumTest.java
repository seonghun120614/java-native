package io.github.seonghun.livecoding.p01_twosum;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[01] Two Sum")
class TwoSumTest {

    private final TwoSum sut = new MyTwoSumSolution();

    private static void assertValidPair(int[] nums, int target, int[] result) {
        assertNotNull(result);
        assertEquals(2, result.length, "답이 있는데 길이 2 배열이 아님: " + Arrays.toString(result));
        int i = result[0], j = result[1];
        assertTrue(0 <= i && i < j && j < nums.length, "인덱스 조건 i < j 위반: " + Arrays.toString(result));
        assertEquals((long) target, (long) nums[i] + nums[j], "합이 target 이 아님");
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example1() {
            int[] nums = {2, 7, 11, 15};
            assertArrayEquals(new int[]{0, 1}, sut.twoSum(nums, 9));
        }

        @Test
        void answerNotAtFront() {
            int[] nums = {3, 2, 4};
            assertArrayEquals(new int[]{1, 2}, sut.twoSum(nums, 6));
        }

        @Test
        void noAnswer() {
            assertEquals(0, sut.twoSum(new int[]{1, 2}, 10).length);
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 배열 / 원소 1개")
        void emptyAndSingle() {
            assertEquals(0, sut.twoSum(new int[]{}, 0).length);
            assertEquals(0, sut.twoSum(new int[]{5}, 10).length, "같은 원소를 두 번 쓰면 안 됨");
        }

        @Test
        @DisplayName("같은 값 두 개")
        void duplicates() {
            assertArrayEquals(new int[]{0, 1}, sut.twoSum(new int[]{3, 3}, 6));
        }

        @Test
        @DisplayName("음수와 0")
        void negativesAndZero() {
            int[] nums = {-3, 4, 3, 90, 0};
            assertValidPair(nums, 0, sut.twoSum(nums, 0));
            int[] zeros = {0, 1, 0};
            assertValidPair(zeros, 0, sut.twoSum(zeros, 0));
        }

        @Test
        @DisplayName("int 경계값: 정상 합")
        void extremes() {
            int[] nums = {Integer.MAX_VALUE, Integer.MIN_VALUE, 5};
            assertValidPair(nums, -1, sut.twoSum(nums, -1));
        }

        @Test
        @DisplayName("오버플로우: MAX + 1 은 MIN 이 아니다")
        void overflowMustNotMatch() {
            int[] nums = {Integer.MAX_VALUE, 1};
            assertEquals(0, sut.twoSum(nums, Integer.MIN_VALUE).length,
                    "int 오버플로우로 생긴 '가짜 합' 을 정답으로 반환함");
            int[] nums2 = {Integer.MIN_VALUE, -1};
            assertEquals(0, sut.twoSum(nums2, Integer.MAX_VALUE).length,
                    "int 언더플로우로 생긴 '가짜 합' 을 정답으로 반환함");
        }

        @Test
        @DisplayName("입력 배열을 변경하지 않는다")
        void doesNotMutate() {
            int[] nums = {5, 1, 4, 2, 3};
            int[] copy = nums.clone();
            assertValidPair(copy, 9, sut.twoSum(nums, 9));
            assertArrayEquals(copy, nums);
        }

        @Test
        @DisplayName("랜덤 소규모 — 브루트포스와 비교")
        void randomAgainstBruteForce() {
            Random r = new Random(1);
            for (int t = 0; t < 2000; t++) {
                int[] nums = r.ints(r.nextInt(12), -10, 11).toArray();
                int target = r.nextInt(-20, 21);
                boolean exists = false;
                for (int i = 0; i < nums.length; i++)
                    for (int j = i + 1; j < nums.length; j++)
                        if (nums[i] + nums[j] == target) exists = true;
                int[] res = sut.twoSum(nums, target);
                if (exists) assertValidPair(nums, target, res);
                else assertEquals(0, res.length, "답이 없는데 " + Arrays.toString(res) + " 반환");
            }
        }
    }

    @Nested
    @DisplayName("성능 (n = 1,000,000)")
    class Performance {
        @Test
        @DisplayName("답이 없는 경우 — O(n^2) 이면 시간 초과")
        void noAnswerLarge() {
            int n = 1_000_000;
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) nums[i] = i * 2; // 모두 짝수
            int[] res = Perf.within(2000, "O(n)", () -> sut.twoSum(nums, 1)); // 홀수 target
            assertEquals(0, res.length);
        }

        @Test
        @DisplayName("답이 맨 끝에 있는 경우")
        void answerAtEnd() {
            int n = 1_000_000;
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) nums[i] = i * 2;
            nums[n - 1] = 1;
            nums[n - 2] = 2;
            int[] res = Perf.within(2000, "O(n)", () -> sut.twoSum(nums, 3));
            assertValidPair(nums, 3, res);
        }
    }
}
