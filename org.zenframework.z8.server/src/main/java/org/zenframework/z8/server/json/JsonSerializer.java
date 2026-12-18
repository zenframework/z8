package org.zenframework.z8.server.json;

import java.io.IOException;

import org.zenframework.z8.server.json.parser.JsonObject;
import org.zenframework.z8.server.runtime.OBJECT;

public interface JsonSerializer<T extends OBJECT> {
	public static String JsonSerializerAttribute = "jsonSerializer";

	/**
	 * Explicitly declares whether this serializer has the authority to bypass and
	 * override {@link JsonSerializable} interface.
	 */
	default boolean overridesSerializable() {
		return false;
	}

	JsonObject toJson(T instance) throws IOException;

	T fromJson(JsonObject json, Class<? extends T> instanceClass) throws IOException, ClassNotFoundException;
}
