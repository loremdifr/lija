package values;

import REPL.Env;
import grammar.Expr;
import grammar.Operator;
import grammar.SpecialForm;
import types.Type;


public sealed interface Value permits
	Value.TypeValue,
	Value.IntValue,
	Value.FloatValue,
	Value.CharValue,
	Value.BoolValue,
	Value.SymbolValue,
	Value.NullValue,
	Value.OperatorValue,
	Value.SpecialFormValue,
	Value.UserFunctionValue,
	StringValue,
	ListValue,
	FunctionValue
{
	record CharValue(char value) implements Value{}
	record BoolValue(boolean value) implements Value{}
	record SymbolValue(String value) implements Value{}
	record NullValue() implements Value{}

	record IntValue(int value) implements Value{
		public IntValue(String str_val){
			this(Integer.parseInt(str_val));
		}
	}

	record FloatValue(float value) implements Value{
		public FloatValue(String str_val){
			this(Float.parseFloat(str_val));
		}
	}

	record OperatorValue(Operator value) implements Value{
		public OperatorValue(String string_value, Operator operator){
			this(operator);
			assert(string_value.equals(operator.symbol())
				|| string_value.equals(operator.expands_to()));
		}
	}

	record SpecialFormValue(SpecialForm value) implements Value{
		public SpecialFormValue(String value_string, SpecialForm value){
			this(value);
			assert(value_string.equals(value.getExpectedToken()));
		}
	}

	record TypeValue(Type value) implements Value{
		public TypeValue(String value_string, Type value){
			this(value);
			assert(value_string.equals(Expr.type_to_string(value)));
		}
	}

	record UserFunctionValue(
		ListValue fn_body,
		ListValue params,
		Env env
	) implements Value{}

}
