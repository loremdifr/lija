package grammar;
import types.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum TypePromotion{

	INT_TO_FLOAT(IntegerType.class, FloatType.class),
	INT_TO_STRING(IntegerType.class, StringType.class)
	//TODO:
	;

	// terrible syntax
	private Class<? extends BaseType> from;
	private Class<? extends BaseType> to;

	TypePromotion(
		Class<? extends BaseType> from,
		Class<? extends BaseType> to
	){
		this.from = from;
		this.to = to;
	}

	//static

	//java give me typedefs for the love of god
	private static final Map<
			Class<? extends BaseType>,
			Set< Class<? extends BaseType> >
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
		Class<? extends BaseType> from,
		Class<? extends BaseType> to
	){
		final var to_set = promotes_to.get(from);
		if(to_set == null) return false;
		if(!to_set.contains(to)) return false;
		return true;
	}


}
