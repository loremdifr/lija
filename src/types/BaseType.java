package types;

import java.util.concurrent.atomic.AtomicLong;

abstract public class BaseType{

	static private final AtomicLong next_id = new AtomicLong(0);
	private final long id;

	public BaseType(){
		id = next_id.getAndIncrement();
	}

	public long id(){ return id; }

	//TODO: move this to the if special form,
	//      or express as data in the type promotion rules
	public boolean isTruthy(){
		return switch(this){
			case FalseType _   -> false;
			case NullType _    -> false;
			case ListType l    -> !l.isEmpty();
			case IntegerType i -> i.value() != 0;
			case FloatType f   -> f.value() != 0.0;
			case StringType s  -> !s.value().isEmpty();
			default            -> true;
		};
	}

	public String toSource(){
		return this.toString();
	}

	public String toPrint(){
		return this.toString();
	}

}
