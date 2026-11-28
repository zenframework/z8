package org.zenframework.z8.server.base.eval;

import org.zenframework.z8.server.base.json.parser.JsonArray;
import org.zenframework.z8.server.base.json.parser.JsonObject;
import org.zenframework.z8.server.expression.DefaultContext;
import org.zenframework.z8.server.expression.Value;
import org.zenframework.z8.server.runtime.IObject;
import org.zenframework.z8.server.runtime.OBJECT;
import org.zenframework.z8.server.runtime.RCollection;
import org.zenframework.z8.server.types.bool;
import org.zenframework.z8.server.types.date;
import org.zenframework.z8.server.types.datespan;
import org.zenframework.z8.server.types.decimal;
import org.zenframework.z8.server.types.integer;
import org.zenframework.z8.server.types.primary;
import org.zenframework.z8.server.types.string;

public class Eval extends OBJECT {
	public static class CLASS<T extends OBJECT> extends OBJECT.CLASS<T> {
		public CLASS(IObject container) {
			super(container);
			setJavaClass(Eval.class);
		}

		@Override
		public Object newObject(IObject container) {
			return new Eval(container);
		}
	}

	private final DefaultContext context = new DefaultContext(DefaultContext.create());
	private final org.zenframework.z8.server.expression.Expression expression = new org.zenframework.z8.server.expression.Expression().setContext(context);

	public Eval(IObject container) {
		super(container);
	}

	@SuppressWarnings("unchecked")
	public Eval.CLASS<? extends Eval> z8_setVariable(string name, primary value) {
		context.setVariable(name.get(), value);
		return (Eval.CLASS<? extends Eval>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public Eval.CLASS<? extends Eval> z8_setVariable(string name, JsonObject.CLASS<? extends JsonObject> value) {
		context.setVariable(name.get(), value != null ? value.get().get() : null);
		return (Eval.CLASS<? extends Eval>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public Eval.CLASS<? extends Eval> z8_setVariable(string name, JsonArray.CLASS<? extends JsonArray> value) {
		context.setVariable(name.get(), value.get().get());
		return (Eval.CLASS<? extends Eval>) getCLASS();
	}

	@SuppressWarnings("unchecked")
	public Eval.CLASS<? extends Eval> z8_clear() {
		context.clear();
		expression.clear();
		return (Eval.CLASS<? extends Eval>) getCLASS();
	}

	public string z8_getContextInfo() {
		return new string(context.toString());
	}

	public RCollection<string> z8_getErrors() {
		RCollection<string> errors = new RCollection<string>(expression.getErrors().size(), false);
		for (String error : expression.getErrors())
			errors.add(new string(error));
		return errors;
	}

	public primary z8_evaluatePrimary(string expression) {
		Value value = this.expression.evaluateExpression(expression.get());

		if (!value.isEvaluated())
			throw new IllegalStateException("Evaluation error: " + value);

		Object result = value.get();

		if (result instanceof primary)
			return (primary) result;


		throw new IllegalStateException("Decimal result expected: " + result);
	}

	public decimal z8_evaluateDecimal(string expression) {
		Value value = this.expression.evaluateExpression(expression.get());

		if (!value.isEvaluated())
			throw new IllegalStateException("Evaluation error: " + value);

		Object result = value.get();

		if (result instanceof decimal)
			return (decimal) result;
		if (result instanceof integer)
			return ((integer) result).decimal();
		if (result instanceof date)
			return ((date) result).z8_ticks().decimal();
		if (result instanceof datespan)
			return ((datespan) result).z8_milliseconds().decimal();
		if (result instanceof bool)
			return ((bool) result).get() ? new decimal(1) : decimal.Zero;
		if (result instanceof string)
			return new decimal((string) result);


		throw new IllegalStateException("Decimal result expected: " + result);
	}

	public bool z8_evaluateBoolean(string expression) {
		Value value = this.expression.evaluateExpression(expression.get());

		if (!value.isEvaluated())
			throw new IllegalStateException("Evaluation error: " + value);

		Object result = value.get();

		if (result instanceof bool)
			return (bool) result;
		if (result instanceof decimal)
			return new bool(((decimal) result).round());
		if (result instanceof integer)
			return new bool((integer) result);
		if (result instanceof date)
			return new bool(((date) result).z8_ticks());
		if (result instanceof datespan)
			return new bool(((datespan) result).z8_milliseconds());
		if (result instanceof string)
			return new bool(((string) result).get());

		throw new IllegalStateException("Boolean result expected: " + result);
	}

	public string z8_evaluateText(string expression) {
		Object result = expression != null ? this.expression.evaluateText(expression.get()) : null;
		return new string(result == null ? "null" : result.toString());
	}

}
