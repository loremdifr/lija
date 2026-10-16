package values;

import etc.ID;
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
	StringValue,
	ListValue,
	FunctionValue,
	UserFunctionValue
{
	long id();

	record CharValue(long id, char value) implements Value{
		public CharValue(char value){ this(ID.next(), value); }
	}

	record BoolValue(long id, boolean value) implements Value{
		public BoolValue(boolean value){ this(ID.next(), value); }
	}

	record SymbolValue(long id, String value) implements Value{
		public SymbolValue(String value){ this(ID.next(), value); }
	}

	record NullValue(long id) implements Value{
		public NullValue(){ this(ID.next()); }
	}

	record IntValue(long id, int value) implements Value{
		public IntValue(String str_val){
			this(ID.next(), Integer.parseInt(str_val));
		}

		public IntValue(int int_val){
			this(ID.next(), int_val);
		}
	}

	record FloatValue(long id, float value) implements Value{
		public FloatValue(String str_val){
			this(ID.next(), Float.parseFloat(str_val));
		}

		public FloatValue(float float_val){
			this(ID.next(), float_val);
		}
	}

	record OperatorValue(long id, Operator value) implements Value{
		public OperatorValue(String string_value, Operator operator){
			this(ID.next(), operator);
			assert(string_value.equals(operator.symbol())
				|| string_value.equals(operator.expands_to()));
		}
	}

	record SpecialFormValue(long id, SpecialForm value) implements Value{
		public SpecialFormValue(String value_string, SpecialForm value){
			this(ID.next(), value);
			assert(value_string.equals(value.getExpectedToken()));
		}
	}

	record TypeValue(long id, Type value) implements Value{
		public TypeValue(String value_string, Type value){
			this(ID.next(), value);
			assert(value_string.equals(Expr.type_to_string(value)));
		}
	}

}
