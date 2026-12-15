package io.github.seonghun.livecoding.support;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.fail;

/** 구현 객체의 필드를 훑어 "사용 금지" 타입이 쓰였는지 검사한다. */
public final class Reflect {

    private Reflect() {
    }

    public static void assertNoFieldValue(Object target, Predicate<Object> forbidden, String message) {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(target);
                    if (v != null && forbidden.test(v)) {
                        fail(message + " — 필드 '" + f.getName() + "' : " + v.getClass().getName());
                    }
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // 접근 불가 필드는 건너뜀
                }
            }
        }
    }
}
