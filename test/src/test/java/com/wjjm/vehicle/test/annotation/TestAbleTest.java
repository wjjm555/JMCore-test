package com.wjjm.vehicle.test.annotation;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class TestAbleTest {

    @Test
    public void testTarget() {
        Target target = TestAble.class.getAnnotation(Target.class);
        assertNotNull(target);
        assertArrayEquals(new ElementType[]{
                ElementType.METHOD, ElementType.PARAMETER, ElementType.CONSTRUCTOR, ElementType.FIELD
        }, target.value());
    }

    @Test
    public void testRetention() {
        Retention retention = TestAble.class.getAnnotation(Retention.class);
        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    @Test
    public void testDefaultValues() throws Exception {
        Method comment = TestAble.class.getMethod("comment");
        assertEquals("", comment.getDefaultValue());

        Method initialization = TestAble.class.getMethod("initialization");
        assertEquals(false, initialization.getDefaultValue());

        Method unableDeliver = TestAble.class.getMethod("unableDeliver");
        assertEquals(false, unableDeliver.getDefaultValue());

        Method mainThread = TestAble.class.getMethod("mainThread");
        assertEquals(false, mainThread.getDefaultValue());
    }
}
