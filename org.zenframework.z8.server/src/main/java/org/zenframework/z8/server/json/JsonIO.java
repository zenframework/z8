package org.zenframework.z8.server.json;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.zenframework.z8.server.json.parser.JsonArray;
import org.zenframework.z8.server.json.parser.JsonObject;
import org.zenframework.z8.server.request.Loader;
import org.zenframework.z8.server.runtime.OBJECT;
import org.zenframework.z8.server.types.primary;

public class JsonIO {
	private static final String JsonClass = "class";
	private static final String JsonKey = "key";
	private static final String JsonValue = "value";
	private static final JsonSerializer<?> NoSerializer = new JsonSerializer<OBJECT>() {
		@Override
		public JsonObject toJson(OBJECT instance) throws IOException {
			throw new IOException("No serializer");
		}

		@Override
		public OBJECT fromJson(JsonObject json, Class<? extends OBJECT> instanceClass) throws IOException, ClassNotFoundException {
			throw new IOException("No serializer");
		}
	};

	private static final Map<String, Class<?>> Classes = new ConcurrentHashMap<String, Class<?>>();
	private static final Map<String, Constructor<?>> Constructors = new ConcurrentHashMap<String, Constructor<?>>();
	private static final Map<Class<?>, JsonSerializer<?>> Serializers = new ConcurrentHashMap<Class<?>, JsonSerializer<?>>();

	private JsonIO() { }

	// --- REFLECTION INFRASTRUCTURE ---
	private static JsonObject NullObject() {
		JsonObject nullObject = new JsonObject();
		nullObject.put(JsonClass, "null");
		nullObject.put(JsonValue, "null");

		return nullObject;
	}

	private static Class<?> getClass(String name) {
		try {
			Class<?> cls = Classes.get(name);
			if (cls != null)
				return cls;
			cls = Class.forName(name);
			Classes.put(name, cls);
			return cls;
		} catch (Throwable e) {
			throw new RuntimeException("JsonIO: Failed to load class " + name, e);
		}
	}

	private static Constructor<?> getConstructor(String className, Class<?>[] parameters) {
		try {
			String paramTypeStr = (parameters != null && parameters.length > 0) ?  Arrays.toString(parameters) : "void";
			String cacheKey = className + ":" + paramTypeStr;
			Constructor<?> constructor = Constructors.get(cacheKey);
			if (constructor != null)
				return constructor;

			constructor = getClass(className).getDeclaredConstructor(parameters);
			constructor.setAccessible(true);
			Constructors.put(cacheKey, constructor);
			return constructor;
		} catch (Throwable e) {
			throw new RuntimeException("JsonIO: Constructor not found for class " + className, e);
		}
	}

	private static Object newObject(String name, Class<?>[] arguments, Object[] parameters) {
		try {
			return getConstructor(name, arguments).newInstance(parameters);
		} catch (Throwable e) {
			throw new RuntimeException("JsonIO: Failed to instantiate class " + name, e);
		}
	}

	private static JsonSerializer<?> getSerializer(Class<?> clazz) {
		JsonSerializer<?> cached = Serializers.get(clazz);
		if(cached != null)
			return cached == NoSerializer ? null : cached;

		//cached == null
		try {
			if (!OBJECT.class.isAssignableFrom(clazz))
				return cached;

			String serializerClass = Loader.loadClass(clazz.getName()).getAttribute(JsonSerializer.JsonSerializerAttribute);
			if (serializerClass == null || serializerClass.trim().isEmpty())
				return cached;

			cached = (JsonSerializer<?>)newObject(serializerClass.trim(), null, null);
			return cached;
		} finally {
			Serializers.put(clazz, cached == null ? NoSerializer : cached);
		}
	}

	@SuppressWarnings("unchecked")
	private static <T extends OBJECT> JsonObject serializeWith(JsonSerializer<T> serializer, Object object) throws IOException {
		return serializer.toJson((T) object);
	}

	@SuppressWarnings("unchecked")
	private static <T extends OBJECT> T deserializeWith(JsonSerializer<T> serializer, JsonObject value, Class<?> clazz) throws IOException, ClassNotFoundException {
		return serializer.fromJson(value, (Class<? extends T>) clazz);
	}
	// --- END REFLECTION INFRASTRUCTURE ---

	public static JsonObject toJson(Object object) throws IOException {
		if (object == null) {
			return NullObject();
		}

		JsonObject json = new JsonObject();
		Class<?> objectClass = object.getClass();
		JsonSerializer<?> objectSerializer = getSerializer(objectClass);
		json.put(JsonClass, objectClass.getName());

		// --- Standard Java Primitives & Basic Types ---
		if (object instanceof Boolean) {
			json.put(JsonValue, (Boolean) object);
		} else if (object instanceof Byte) {
			json.put(JsonValue, ((Byte) object).intValue());
		} else if (object instanceof Character) {
			json.put(JsonValue, object.toString());
		} else if (object instanceof Short) {
			json.put(JsonValue, ((Short) object).intValue());
		} else if (object instanceof Integer) {
			json.put(JsonValue, (Integer) object);
		} else if (object instanceof Long) {
			json.put(JsonValue, object.toString());
		} else if (object instanceof Float) {
			json.put(JsonValue, ((Float) object).doubleValue());
		} else if (object instanceof Double) {
			json.put(JsonValue, (Double) object);
		} else if (object instanceof String) {
			json.put(JsonValue, (String) object);
		} else if (object instanceof byte[]) {
			json.put(JsonValue, Base64.getEncoder().encodeToString((byte[]) object));

			// --- Primary Types (guid, bool, integer, decimal etc.) ---
		} else if (object instanceof primary) {
			json.put(JsonValue, object.toString());

			// --- Custom Serializable Entities ---
		} else if (objectSerializer != null && objectSerializer.overridesSerializable()) {
			json.put(JsonValue, serializeWith(objectSerializer, object));
		} else if (object instanceof JsonSerializable) {
			json.put(JsonValue, ((JsonSerializable) object).toJson());
		} else if (objectSerializer != null) {
			json.put(JsonValue, serializeWith(objectSerializer, object));

			// --- Arrays, Collections, Maps ---
		} else if (objectClass.isArray()) {
			json.put(JsonValue, serializeArray((Object[]) object));
		} else if (object instanceof Collection) {
			json.put(JsonValue, serializeCollection((Collection<?>) object));
		} else if (object instanceof Map) {
			json.put(JsonValue, serializeMap((Map<?, ?>) object));

		} else if (object instanceof Enum<?>) {
			json.put(JsonValue, ((Enum<?>) object).name());
		} else {
			json.put(JsonValue, object.toString());
		}

		return json;
	}

	public static Object fromJson(JsonObject json) throws IOException, ClassNotFoundException {
		if (json == null) return null;

		String className = json.getString(JsonClass);
		if (className == null || "null".equals(className)) return null;

		Class<?> clazz = getClass(className);
		JsonSerializer<?> objectSerializer = getSerializer(clazz);

		try {
			// --- Standard Java Primitives & Basic Types ---
			if (clazz == Boolean.class) {
				return json.getBoolean(JsonValue);
			} else if (clazz == Byte.class) {
				return (byte) json.getInt(JsonValue);
			} else if (clazz == Character.class) {
				String str = json.getString(JsonValue);
				return str.isEmpty() ? (char) 0 : str.charAt(0);
			} else if (clazz == Short.class) {
				return (short) json.getInt(JsonValue);
			} else if (clazz == Integer.class) {
				return json.getInt(JsonValue);
			} else if (clazz == Long.class) {
				return Long.valueOf(json.getString(JsonValue));
			} else if (clazz == Float.class) {
				return (float) json.getDouble(JsonValue);
			} else if (clazz == Double.class) {
				return json.getDouble(JsonValue);
			} else if (clazz == String.class) {
				return json.getString(JsonValue);
			} else if (clazz == byte[].class) {
				String base64 = json.getString(JsonValue);
				return Base64.getDecoder().decode(base64);

			// --- Primary Types (guid, bool, integer, decimal etc.) ---
			} else if (primary.class.isAssignableFrom(clazz)) {
				String rawValue = json.getString(JsonValue);
				return clazz.cast(newObject(className, new Class<?>[] { String.class }, new Object[] { rawValue }));

				// --- Custom Serializable Entities ---
			} else if (objectSerializer != null && objectSerializer.overridesSerializable()) {
				return deserializeWith(objectSerializer, json.getJsonObject(JsonValue), clazz);
			} else if (JsonSerializable.class.isAssignableFrom(clazz)) {
				Object instance = newObject(className, null, null);
				JsonObject value = json.getJsonObject(JsonValue);
				((JsonSerializable) instance).fromJson(value);
				return instance;
			} else if (objectSerializer != null) {
				return deserializeWith(objectSerializer, json.getJsonObject(JsonValue), clazz);

				// --- Arrays, Collections, Maps ---
			} else if (clazz.isArray()) {
				JsonArray jsonArray = json.getJsonArray(JsonValue);
				return deserializeArray(jsonArray, clazz);
			} else if (Collection.class.isAssignableFrom(clazz)) {
				JsonArray jsonArray = json.getJsonArray(JsonValue);
				return deserializeCollection(jsonArray, className);
			} else if (Map.class.isAssignableFrom(clazz)) {
				JsonArray jsonArray = json.getJsonArray(JsonValue);
				return deserializeMap(jsonArray, className);

			} else if (clazz.isEnum()) {
				String enumName = json.getString(JsonValue);
				@SuppressWarnings({ "unchecked", "rawtypes" })
				Object enumConstant = Enum.valueOf((Class<Enum>) clazz, enumName);
				return enumConstant;
			} else {
				// Fallback matching the exact toJson logic structure
				String rawValue = json.getString(JsonValue);
				return clazz.cast(newObject(className, new Class<?>[]{String.class}, new Object[]{rawValue}));
			}
			
		} catch (IOException | ClassNotFoundException e) {
			throw e;
		} catch (Exception e) {	
			throw new IOException("JsonIO: Failed to deserialize class " + className, e);
		}
	}

	private static JsonArray serializeArray(Object array) throws IOException {
		JsonArray jsonArray = new JsonArray();
		int length = Array.getLength(array);

		for (int i = 0; i < length; i++) {
			jsonArray.add(toJson(Array.get(array, i)));
		}
		return jsonArray;
	}

	private static Object deserializeArray(JsonArray jsonArray, Class<?> clazz) throws Exception {
		Class<?> componentType = clazz.getComponentType();
		int length = jsonArray != null ? jsonArray.size() : 0;
		Object array = Array.newInstance(componentType, length);

		for (int i = 0; i < length; i++) {
			Array.set(array, i, fromJson(jsonArray.getJsonObject(i)));
		}
		return array;
	}

	private static JsonArray serializeCollection(Collection<?> collection) throws IOException {
		JsonArray jsonArray = new JsonArray();
		for (Object item : collection) {
			jsonArray.add(toJson(item));
		}
		return jsonArray;
	}

	private static Collection<Object> deserializeCollection(JsonArray jsonArray, String className) throws Exception {
		@SuppressWarnings("unchecked")
		Collection<Object> collection = (Collection<Object>) newObject(className, new Class<?>[]{}, new Object[]{});

		if (jsonArray != null) {
			int length = jsonArray.size();
			for (int i = 0; i < length; i++) {
				collection.add(fromJson(jsonArray.getJsonObject(i)));
			}
		}
		return collection;
	}

	private static JsonArray serializeMap(Map<?, ?> map) throws IOException {
		JsonArray jsonArray = new JsonArray();

		for (Map.Entry<?, ?> entry : map.entrySet()) {
			JsonObject pair = new JsonObject();
			pair.put(JsonKey, toJson(entry.getKey()));
			pair.put(JsonValue, toJson(entry.getValue()));
			jsonArray.add(pair);
		}

		return jsonArray;
	}

	private static Map<Object, Object> deserializeMap(JsonArray jsonArray, String className) throws Exception {
		@SuppressWarnings("unchecked")
		Map<Object, Object> map = (Map<Object, Object>) newObject(className, new Class<?>[]{}, new Object[]{});
		if (jsonArray != null) {
			int length = jsonArray.size();
			for (int i = 0; i < length; i++) {
				JsonObject pair = jsonArray.getJsonObject(i);

				Object restoredKey = fromJson(pair.getJsonObject(JsonKey));
				Object restoredValue = fromJson(pair.getJsonObject(JsonValue));
				
				map.put(restoredKey, restoredValue);
			}
		}
		return map;
	}
}
