package dev.multiclient.menu;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/** Aufrufe über den Namen (26.x ist nicht verschleiert), damit Namensänderungen nichts kaputt machen. */
final class R {
	private static final ConcurrentHashMap<String, Object> CACHE = new ConcurrentHashMap<>();
	private static final Object NONE = new Object();

	private R() {}

	static Object get(Object o, String name) {
		if (o == null) return null;
		try { Field f = field(o.getClass(), name); return f == null ? null : f.get(o); } catch (Exception e) { return null; }
	}

	static void set(Object o, String name, Object v) {
		if (o == null) return;
		try { Field f = field(o.getClass(), name); if (f != null) f.set(o, v); } catch (Exception ignored) {}
	}

	static Object call(Object o, String name, Object... args) {
		if (o == null) return null;
		try { Method m = method(o.getClass(), name, args); return m == null ? null : m.invoke(o, args); } catch (Exception e) { return null; }
	}

	private static Field field(Class<?> c, String name) {
		String k = "F" + c.getName() + "#" + name;
		Object f = CACHE.computeIfAbsent(k, x -> {
			for (Class<?> t = c; t != null; t = t.getSuperclass()) {
				try { Field ff = t.getDeclaredField(name); ff.setAccessible(true); return ff; } catch (Exception ignored) {}
			}
			return NONE;
		});
		return f == NONE ? null : (Field) f;
	}

	private static Method method(Class<?> c, String name, Object[] args) {
		StringBuilder sb = new StringBuilder("M").append(c.getName()).append('#').append(name);
		for (Object a : args) sb.append(',').append(a == null ? "null" : a.getClass().getName());
		Object m = CACHE.computeIfAbsent(sb.toString(), x -> {
			for (Class<?> t = c; t != null; t = t.getSuperclass()) {
				for (Method mm : t.getDeclaredMethods()) {
					if (!mm.getName().equals(name) || mm.getParameterCount() != args.length) continue;
					if (!fits(mm.getParameterTypes(), args)) continue;
					try { mm.setAccessible(true); return mm; } catch (Exception ignored) {}
				}
			}
			for (Method mm : c.getMethods()) if (mm.getName().equals(name) && mm.getParameterCount() == args.length && fits(mm.getParameterTypes(), args)) return mm;
			return NONE;
		});
		return m == NONE ? null : (Method) m;
	}

	private static boolean fits(Class<?>[] types, Object[] args) {
		for (int i = 0; i < types.length; i++) {
			Class<?> t = box(types[i]);
			if (args[i] != null && !t.isInstance(args[i])) return false;
		}
		return true;
	}

	private static Class<?> box(Class<?> t) {
		if (!t.isPrimitive()) return t;
		if (t == boolean.class) return Boolean.class;
		if (t == int.class) return Integer.class;
		if (t == double.class) return Double.class;
		if (t == float.class) return Float.class;
		if (t == long.class) return Long.class;
		return Object.class;
	}
}
