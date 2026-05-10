package dev.santi514.packetviewer.client.screen.util;

import com.google.gson.internal.Primitives;

import java.lang.reflect.Array;
import java.util.StringJoiner;

public class ObjectUtil {

    public static boolean isPrimitiveOrWrapper(Object value) {
        if (value == null) return false;
        final Class<?> clazz = value.getClass();
        return clazz.isPrimitive()
            || clazz == Boolean.class
            || clazz == Byte.class
            || clazz == Short.class
            || clazz == Character.class
            || clazz == Integer.class
            || clazz == Long.class
            || clazz == Float.class
            || clazz == Double.class;
    }

    public static boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() || Primitives.isWrapperType(clazz);
    }

    public static boolean isPrimitiveOrWrapperArray(Object value) {
        if (value == null) return false;
        final Class<?> clazz = value.getClass();
        if (!clazz.isArray()) return false;
        final Class<?> component = clazz.getComponentType();
        return component.isPrimitive() || isPrimitiveOrWrapper(component);
    }

    public static String stringifyArray(Object array) {
        final int length = Array.getLength(array);
        final StringJoiner joiner = new StringJoiner(", ", "[", "]");
        for (int i = 0; i < length; i++) {
            joiner.add(String.valueOf(Array.get(array, i)));
        }
        return joiner.toString();
    }

}
