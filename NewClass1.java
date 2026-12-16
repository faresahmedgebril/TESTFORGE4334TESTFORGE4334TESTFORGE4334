/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ServiceAccess {

    static final Object NOT_FOUND = new Object();

    private ServiceAccess() {
    }

    static Object invokeOptional(Object target, String[] methodNames, Object... args) throws SQLException {
        if (target == null) {
            return NOT_FOUND;
        }

        for (String methodName : methodNames) {
            for (Method method : target.getClass().getMethods()) {
                if (!method.getName().equals(methodName) || method.getParameterCount() != args.length) {
                    continue;
                }

                if (!matches(method.getParameterTypes(), args)) {
                    continue;
                }

                try {
                    return method.invoke(target, args);
                } catch (IllegalAccessException ex) {
                    throw new SQLException("Cannot access " + methodName + " on " + target.getClass().getSimpleName(), ex);
                } catch (InvocationTargetException ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    if (cause instanceof SQLException sqlException) {
                        throw sqlException;
                    }
                    throw new SQLException(cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage(), cause);
                }
            }
        }

        return NOT_FOUND;
    }

    static Object invokeRequired(Object target, String[] methodNames, Object... args) throws SQLException {
        Object result = invokeOptional(target, methodNames, args);
        if (result == NOT_FOUND) {
            throw new SQLException("No compatible method found on " + (target == null ? "null service" : target.getClass().getSimpleName()));
        }
        return result;
    }

    static boolean matches(Class<?>[] parameterTypes, Object[] args) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (args[i] == null) {
                if (parameterTypes[i].isPrimitive()) {
                    return false;
                }
                continue;
            }

            Class<?> expected = wrap(parameterTypes[i]);
            if (!expected.isAssignableFrom(args[i].getClass())) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) return type;
        if (type == long.class) return Long.class;
        if (type == int.class) return Integer.class;
        if (type == boolean.class) return Boolean.class;
        if (type == double.class) return Double.class;
        if (type == float.class) return Float.class;
        if (type == short.class) return Short.class;
        if (type == byte.class) return Byte.class;
        if (type == char.class) return Character.class;
        return type;
    }

    static Object read(Object target, String... propertyNames) {
        if (target == null) return null;

        if (target instanceof Map<?, ?> map) {
            for (String name : propertyNames) {
                if (map.containsKey(name)) return map.get(name);
                String normalized = normalize(name);
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (normalize(String.valueOf(entry.getKey())).equals(normalized)) return entry.getValue();
                }
            }
        }

        for (String name : propertyNames) {
            String suffix = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            for (String getter : new String[]{"get" + suffix, "is" + suffix, name}) {
                try {
                    Method method = target.getClass().getMethod(getter);
                    if (method.getParameterCount() == 0) return method.invoke(target);
                } catch (ReflectiveOperationException ignored) {
                }
            }

            try {
                Field field = target.getClass().getDeclaredField(name);
                if (!Modifier.isPublic(field.getModifiers())) field.setAccessible(true);
                return field.get(target);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }

        return null;
    }

    static List<?> asList(Object value) {
        if (value == null || value == NOT_FOUND) return List.of();
        if (value instanceof List<?> list) return list;
        if (value instanceof Collection<?> collection) return new ArrayList<>(collection);
        if (value instanceof Iterable<?> iterable) {
            List<Object> result = new ArrayList<>();
            iterable.forEach(result::add);
            return result;
        }
        if (value.getClass().isArray()) {
            List<Object> result = new ArrayList<>();
            for (int i = 0; i < Array.getLength(value); i++) result.add(Array.get(value, i));
            return result;
        }
        if (value instanceof Map<?, ?>) return List.of(value);
        return List.of(value);
    }

    static Map<String, Object> toMap(Object value) {
        if (value instanceof Map<?, ?> source) {
            Map<String, Object> result = new LinkedHashMap<>();
            source.forEach((key, item) -> result.put(String.valueOf(key), item));
            return result;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        String[][] properties = {
            {"id", "getId", "id"},
            {"projectId", "getProjectId", "projectId"},
            {"projectKey", "getProjectKey", "projectKey"},
            {"projectName", "getProjectName", "projectName"},
            {"name", "getName", "name"},
            {"title", "getTitle", "title"},
            {"runCode", "getRunCode", "runCode"},
            {"environment", "getEnvironment", "environment"},
            {"buildVersion", "getBuildVersion", "buildVersion"},
            {"status", "getStatus", "status"},
            {"totalRunCases", "getTotalRunCases", "totalRunCases"},
            {"totalExecuted", "getTotalExecuted", "totalExecuted"},
            {"passed", "getPassed", "passed"},
            {"failed", "getFailed", "failed"},
            {"blocked", "getBlocked", "blocked"},
            {"notRun", "getNotRun", "notRun"},
            {"passRate", "getPassRate", "passRate"},
            {"severity", "getSeverity", "severity"},
            {"openCount", "getOpenCount", "openCount"},
            {"createdAt", "getCreatedAt", "createdAt"},
            {"startedAt", "getStartedAt", "startedAt"},
            {"description", "getDescription", "description"}
        };

        for (String[] property : properties) {
            Object item = read(value, property[0]);
            if (item != null) result.put(property[0], item);
        }
        if (result.isEmpty() && value != null) result.put("value", value.toString());
        return result;
    }

    static String stringValue(Object value) {
        return value == null ? "—" : String.valueOf(value);
    }

    static long longValue(Object value) {
        if (value instanceof Number number) return number.longValue();
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (RuntimeException ex) {
            return 0L;
        }
    }

    static double doubleValue(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (RuntimeException ex) {
            return 0.0;
        }
    }

    static String normalize(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }
}
