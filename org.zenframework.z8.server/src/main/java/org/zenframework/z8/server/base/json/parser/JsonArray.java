package org.zenframework.z8.server.base.json.parser;

import org.zenframework.z8.server.json.parser.JsonUtils;
import org.zenframework.z8.server.runtime.IObject;
import org.zenframework.z8.server.runtime.OBJECT;
import org.zenframework.z8.server.runtime.RCollection;
import org.zenframework.z8.server.types.bool;
import org.zenframework.z8.server.types.date;
import org.zenframework.z8.server.types.decimal;
import org.zenframework.z8.server.types.guid;
import org.zenframework.z8.server.types.integer;
import org.zenframework.z8.server.types.primary;
import org.zenframework.z8.server.types.string;

public class JsonArray extends OBJECT {

	public static class CLASS<T extends JsonArray> extends OBJECT.CLASS<T> {
		public CLASS() {
			this(null);
		}

		public CLASS(IObject container) {
			super(container);
			setJavaClass(JsonArray.class);
		}

		@Override
		public Object newObject(IObject container) {
			return new JsonArray(container);
		}
	}

	private org.zenframework.z8.server.json.parser.JsonArray array = new org.zenframework.z8.server.json.parser.JsonArray();

	public JsonArray(IObject container) {
		super(container);
	}

	public org.zenframework.z8.server.json.parser.JsonArray get() {
		return array;
	}

	public void set(org.zenframework.z8.server.json.parser.JsonArray array) {
		this.array = array;
	}

	public org.zenframework.z8.server.json.parser.JsonArray getInternalArray() {
		return array;
	}

	public string string() {
		return new string(toString());
	}

	public void operatorAssign(string source) {
		array = source.isEmpty() ? new org.zenframework.z8.server.json.parser.JsonArray() : new org.zenframework.z8.server.json.parser.JsonArray(source.get());
	}

	@SuppressWarnings("rawtypes")
	public void operatorAssign(RCollection values) {
		array = new org.zenframework.z8.server.json.parser.JsonArray(values);
	}

	public JsonArray.CLASS<JsonArray> operatorAdd(JsonArray.CLASS<? extends JsonArray> x) {
		JsonArray.CLASS<JsonArray> y = new JsonArray.CLASS<JsonArray>();
		y.get().get().addAll(array);
		y.get().get().addAll(x.get().get());
		return y;
	}

	public bool z8_isEmpty() {
		return new bool(array.size() == 0);
	}

	public integer z8_length() {
		return new integer(array.size());
	}

	public integer z8_size() {
		return new integer(array.size());
	}

	public string z8_getString(integer i) {
		String value = array.getString(i.getInt());
		return value != null ? new string(value) : null;
	}

	public integer z8_getInt(integer i) {
		return array.getInteger(i.getInt());
	}

	public decimal z8_getDecimal(integer i) {
		return array.getDecimal(i.getInt());
	}

	public bool z8_getBool(integer i) {
		return array.getBool(i.getInt());
	}

	public guid z8_getGuid(integer i) {
		return array.getGuid(i.getInt());
	}

	public date z8_getDate(integer i) {
		return array.getDate(i.getInt());
	}

	public JsonArray.CLASS<? extends JsonArray> z8_getJsonArray(integer i) {
		return getJsonArray(array.getJsonArray(i.getInt()));
	}

	public JsonObject.CLASS<? extends JsonObject> z8_getJsonObject(integer i) {
		return JsonObject.getJsonObject(array.getJsonObject(i.getInt()));
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_add(primary value) {
		array.add(JsonUtils.unwrap(value));
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_add(JsonArray.CLASS<? extends JsonArray> value) {
		array.add(value.get().get());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_add(JsonObject.CLASS<? extends JsonObject> value) {
		array.add(value.get().getInternalObject());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_insert(integer index, primary value) {
		array.insert(index.getInt(), JsonUtils.unwrap(value));
		return (JsonArray.CLASS<? extends JsonArray>)getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_insert(integer index, JsonArray.CLASS<? extends JsonArray> value) {
		array.insert(index.getInt(), value.get().get());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_insert(integer index, JsonObject.CLASS<? extends JsonObject> value) {
		array.insert(index.getInt(), value.get().getInternalObject());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_put(integer index, primary value) {
		array.add(index.getInt(), JsonUtils.unwrap(value));
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_put(integer index, JsonArray.CLASS<? extends JsonArray> value) {
		array.add(index.getInt(), value.get().get());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_put(integer index, JsonObject.CLASS<? extends JsonObject> value) {
		array.add(index.getInt(), value.get().getInternalObject());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public JsonArray.CLASS<? extends JsonArray> z8_remove(integer index) {
		array.remove(index.getInt());
		return (JsonArray.CLASS<? extends JsonArray>) getCLASS();
	}

	public RCollection<guid> z8_toGuidArray() {
		RCollection<guid> result = new RCollection<guid>();

		for(int i = 0; i < array.size(); i++)
			result.add(array.getGuid(i));

		return result;
	}

	public RCollection<integer> z8_toIntArray() {
		RCollection<integer> result = new RCollection<integer>();

		for(int i = 0; i < array.size(); i++)
			result.add(new integer(array.getInt(i)));

		return result;
	}

	public RCollection<decimal> z8_toDecimalArray() {
		RCollection<decimal> result = new RCollection<decimal>();

		for(int i = 0; i < array.size(); i++)
			result.add(new decimal(array.getDouble(i)));

		return result;
	}

	public RCollection<string> z8_toStringArray() {
		RCollection<string> result = new RCollection<string>();

		for(int i = 0; i < array.size(); i++) {
			String value = array.getString(i);
			result.add(value != null ? new string(value) : null);
		}

		return result;
	}

	public RCollection<date> z8_toDateArray() {
		RCollection<date> result = new RCollection<date>();

		for(int i = 0; i < array.size(); i++) {
			String value = array.getString(i);
			result.add(value != null ? new date(value) : null);
		}

		return result;
	}

	public RCollection<bool> z8_toBoolArray() {
		RCollection<bool> result = new RCollection<bool>();

		for(int i = 0; i < array.size(); i++) {
			String value = array.getString(i);
			result.add(value != null ? new bool(value) : new bool(false));
		}

		return result;
	}

	@Override
	public String toString() {
		return array.toString();
	}

	@Override
	public string z8_toString() {
		return new string(array.toString());
	}

	@SuppressWarnings("rawtypes")
	public static JsonArray.CLASS<JsonArray> z8_fromArray(RCollection array) {
		if (array == null)
			return null;

		JsonArray.CLASS<JsonArray> jsonArray = new JsonArray.CLASS<JsonArray>(null);
		jsonArray.get().set(new org.zenframework.z8.server.json.parser.JsonArray(array));
		return jsonArray;
	}

	public static JsonArray.CLASS<JsonArray> z8_parse(string source) {
		if (source == null)
			return null;

		JsonArray.CLASS<JsonArray> jsonArray = new JsonArray.CLASS<JsonArray>(null);
		jsonArray.get().set(new org.zenframework.z8.server.json.parser.JsonArray(source.get()));
		return jsonArray;
	}

	public static JsonArray.CLASS<JsonArray> getJsonArray(org.zenframework.z8.server.json.parser.JsonArray json) {
		if (json == null)
			return null;

		JsonArray.CLASS<JsonArray> jsonArray = new JsonArray.CLASS<JsonArray>(null);
		jsonArray.get().set(json);
		return jsonArray;
	}

}
