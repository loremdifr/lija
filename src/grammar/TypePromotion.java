package grammar;
import exceptions.TypeMismatchException;
import types.*;
import types.Type.*;
import values.*;
import values.Value.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum TypePromotion{

	//string
	STRING_TO_BOOL  (Primitive.STRING, Primitive.BOOL),

	//float
	FLOAT_TO_STRING (Primitive.FLOAT,  Primitive.STRING),
	FLOAT_TO_BOOL   (Primitive.FLOAT,  Primitive.BOOL),

	//int
	INT_TO_FLOAT    (Primitive.INT,    Primitive.FLOAT),
	INT_TO_STRING   (Primitive.INT,    Primitive.STRING),
	INT_TO_BOOL     (Primitive.INT,    Primitive.BOOL),

	//char
	CHAR_TO_FLOAT   (Primitive.CHAR,   Primitive.FLOAT),
	CHAR_TO_INT     (Primitive.CHAR,   Primitive.INT),
	CHAR_TO_STRING  (Primitive.CHAR,   Primitive.STRING),

	//bool
	BOOL_TO_INT     (Primitive.BOOL,   Primitive.INT),
	BOOL_TO_FLOAT   (Primitive.BOOL,   Primitive.FLOAT),
	BOOL_TO_STRING  (Primitive.BOOL,   Primitive.STRING),

	//void
	VOID_TO_BOOL    (Primitive.VOID,   Primitive.BOOL),   // false
	VOID_TO_FLOAT   (Primitive.VOID,   Primitive.FLOAT),  // 0.0f
	VOID_TO_INT     (Primitive.VOID,   Primitive.INT),    // 0
	VOID_TO_STRING  (Primitive.VOID,   Primitive.STRING), // "null"
	VOID_TO_CHAR    (Primitive.VOID,   Primitive.CHAR),   // "\n"
	;

	final private Type from;
	final private Type to;

	TypePromotion(Type from, Type to){
		this.from = from;
		this.to = to;
	}

	//static
	private static final Map<Type, Set<Type>> promotes_to;

	static{
		promotes_to = new HashMap<>();
		for(final var promotion : values()){
			final var to_set = promotes_to.getOrDefault(
				promotion.from, new HashSet<>()
			);
			to_set.add(promotion.to);
			promotes_to.put(promotion.from, to_set);
		}

		//NOTE: I don't compute the paths to a type because
		//      that's already done manually in the enum

	}

	static public boolean promotes_to(Type from, Type to){
		final var to_set = promotes_to.get(from);
		if(to_set == null) return false;
		if(!to_set.contains(to)) return false;
		return true;
	}

	//TODO: always check with promotes_to first?
	static public Type common_type(Type a, Type b)
	throws IllegalArgumentException {
		if(a.equals(b)) return a;
		if(promotes_to(a, b)) return b;
		if(promotes_to(b, a)) return a;
		throw new IllegalArgumentException("NO COMMON TYPE EXISTS!");
	}

	//TODO: remove this and use actually type promotion
	//TODO: this should be based on type not on value!
	static public boolean is_truthy(Value type){
		return switch(type){
			case BoolValue b    -> b.value();
			case NullValue _    -> false;
			case ListValue l    -> !l.isEmpty();
			case IntValue i     -> i.value() != 0;
			case FloatValue f   -> f.value() != 0.0;
			case StringValue s  -> !s.value().isEmpty();
			default             -> true;
		};
	}

	//TODO: actually use type promotion, also it shouldn't be value right?
	static public float type_to_float(Value type)
	throws TypeMismatchException{
		return switch(type){
//			case NumericType n -> n.toFloat();
//			case ContainerType e when e.isEmpty() -> 0.0f;
			case FloatValue f -> f.value();
			case IntValue i   -> i.value();
			default -> throw new TypeMismatchException(
				FloatValue.class, type
			);
		};
	}

}
