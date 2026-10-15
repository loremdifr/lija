package grammar;
import exceptions.TypeMismatchException;
import values.*;
import values.Value.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum TypePromotion{

	INT_TO_FLOAT(IntValue.class, FloatValue.class),
	INT_TO_STRING(IntValue.class, StringValue.class)
	//TODO:
	;

	// terrible syntax
	private Class<? extends Value> from;
	private Class<? extends Value> to;

	TypePromotion(
		Class<? extends Value> from,
		Class<? extends Value> to
	){
		this.from = from;
		this.to = to;
	}

	//static

	//java give me typedefs for the love of god
	private static final Map<
			Class<? extends Value>,
			Set< Class<? extends Value> >
		> promotes_to;

	static{
		promotes_to = new HashMap<>();
		for(final var promotion : values()){
			final var to_set = promotes_to.getOrDefault(
				promotion.from, new HashSet<>()
			);
			to_set.add(promotion.to);
			promotes_to.put(promotion.from, to_set);
		}
	}

	static public boolean promotes_to(
		Class<? extends Value> from,
		Class<? extends Value> to
	){
		final var to_set = promotes_to.get(from);
		if(to_set == null) return false;
		if(!to_set.contains(to)) return false;
		return true;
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
