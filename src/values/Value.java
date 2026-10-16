package values;

import com.sun.jdi.CharType;
import etc.ID;
import grammar.SpecialForm;
import types.Type;

import java.util.ArrayList;

public sealed interface Value permits
	Value.IntValue,
	Value.FloatValue,
	Value.CharValue,
	Value.BoolValue,
	Value.SymbolValue,
	Value.NullValue,
	StringValue,
	ListValue,
	FunctionValue,
	OperatorValue,
	UserFunctionValue,
	SpecialFormValue
{
	long id();

	static String to_string(Value value){
		return switch(value){
			case CharValue c          -> ""+c.value;
			case BoolValue b          -> ""+b.value;
			case SymbolValue s        -> s.value;
			case NullValue _          -> "null";
			case IntValue i           -> ""+i.value;
			case FloatValue f         -> ""+f.value;
			case FunctionValue f      -> f.signature().toString();
			case OperatorValue o      -> o.value().symbol();
			case SpecialFormValue sf  -> sf.value().getExpectedToken();
			case StringValue str      -> StringValue.escape(str.value());
			case UserFunctionValue _  -> SpecialForm.FUNCTION.toString();
			case ListValue l          -> {
				final var strings = new ArrayList<String>();
				for(Value lisp_type : l.values()){
					strings.add(lisp_type.toString());
				}
				final var str = String.join(" ", strings);
				yield "("+str+")";
			}
		};
	}

	static String to_source(Value value){
		return switch(value){
			case StringValue str -> "\"%s\"".formatted(
				StringValue.escape(str.value())
			);
			default -> to_string(value);
		};
	}

	static String to_print(Value value){
		return switch(value){
			case StringValue str -> str.value();
			default -> to_string(value);
		};
	}


	// value records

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
}
