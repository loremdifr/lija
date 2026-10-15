package values;

import etc.ID;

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
//	Type type();
	long id();

	default String toSource(){
		return toString();
	}

	default String toPrint(){
		return toString();
	}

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
//
//abstract public class Value<T>{
//
//	static private final AtomicLong next_id = new AtomicLong(0);
//	private final long id;
//	protected final T value;
//
//	public Value(T value){
//		this.id = next_id.getAndIncrement();
//		this.value = value;
//	}
//
//	public long id(){ return id; }
//
//	public T value(){ return value; }
//
//	//TODO: move this to the if special form,
//	//      or express as data in the type promotion rules
////	public boolean isTruthy(){
////		return switch(this){
////			case FalseValue _   -> false;
////			case NullValue _    -> false;
////			case ListValue l    -> !l.isEmpty();
////			case IntegerValue i -> i.value() != 0;
////			case FloatValue f   -> f.value() != 0.0;
////			case StringValue s  -> !s.value().isEmpty();
////			default            -> true;
////		};
////	}
//
////	public String toSource(){
////		return this.toString();
////	}
////
////	public String toPrint(){
////		return this.toString();
////	}
//
//}
