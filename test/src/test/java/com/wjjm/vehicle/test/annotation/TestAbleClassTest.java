package com.wjjm.vehicle.test.annotation;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class TestAbleClassTest {

    @Test
    public void testTarget() {
        Target target = TestAbleClass.class.getAnnotation(Target.class);
        assertNotNull(target);
        assertArrayEquals(new ElementType[]{ElementType.TYPE}, target.value());
    }

    @Test
    public void testRetention() {
        Retention retention = TestAbleClass.class.getAnnotation(Retention.class);
        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    @Test
    public void testSdkHasNoDefaultValue() throws Exception {
        Method sdk = TestAbleClass.class.getMethod("sdk");
        assertNull(sdk.getDefaultValue());
    }

    @Test
    public void testDefaultValues() throws Exception {
        Method comment = TestAbleClass.class.getMethod("comment");
        assertEquals("", comment.getDefaultValue());

        Method allMethodTestAble = TestAbleClass.class.getMethod("allMethodTestAble");
        assertEquals(false, allMethodTestAble.getDefaultValue());
    }
}
