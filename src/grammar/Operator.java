package grammar;

import REPL.ValueEnv;
import exceptions.ArgumentCountMismatchException;
import exceptions.TypeMismatchException;
import types.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;


public enum Operator{

	ADD("+", "add", Operator::add),
	SUBTRACT("-", "sub", Operator::sub),
	MULTIPLY("*", "mul", Operator::mul),
	DIVIDE("/", "div", Operator::div),
	MODULO("%", "mod", Operator::mod),
	IS_EQUAL("==", "eq", Operator::eq),
	IS_NOT_EQUAL("!=", "neq", Operator::neq),
	IS_LESS("<", "lt", Operator::lt),
	IS_LESS_OR_EQUAL("<=", "lte", Operator::lte),
	IS_GREATER(">", "gt", Operator::gt),
	IS_GREATER_OR_EQUAL(">=", "gte", Operator::gte),
	AND("&&", "and", Operator::and),
	OR("||", "or", Operator::or),
	NOT("!", "not", Operator::not),
	;

	private final String symbol;
	private final String expands_to;
	private final LambdaFunction function;

	Operator(
		String symbol,
		String expands_to,
		LambdaFunction function
	){
		this.symbol = symbol;
		this.expands_to = expands_to;
		this.function = function;
	}

	public String symbol(){ return this.symbol; }
	public String expands_to(){ return this.expands_to; }

	// map for easier and faster matching
	final private static Map<String, Operator> from_string_map;
	final private static Map<Operator, FunctionType> to_function_type;

	static {
		from_string_map = new HashMap<>();
		to_function_type = new HashMap<>();
		for(final var operator : values()){
			from_string_map.put(operator.symbol(), operator);
			from_string_map.put(operator.expands_to(), operator);

			//construct all the function types
			//TODO: dynamic dispatch
			to_function_type.put(operator, new FunctionType(
				operator.function,

				//TODO: variadic args for now, specialize later?
				new FunctionSignature(
					new ArrayList<>(),
					BaseType.class,
					BaseType.class
				)

			));
		}
	}

	public static Operator from_string(final String str){
		return from_string_map.get(str);
	}

	public static FunctionType to_function_type(Operator op){
		return to_function_type.get(op);
	}

	private static BaseType add(ValueEnv valueEnv, BaseType[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry + val
		);
	}

	private static BaseType sub(ValueEnv valueEnv, BaseType[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry - val
		);
	}

	private static BaseType mul(ValueEnv valueEnv, BaseType[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry * val
		);
	}

	private static BaseType div(ValueEnv valueEnv, BaseType[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry / val
		);
	}

	private static BaseType mod(ValueEnv valueEnv, BaseType[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry % val
		);
	}

	public static BaseType eq(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) == 0
		);
	}

	public static BaseType neq(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) != 0
		);
	}

	public static BaseType lt(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) < 0
		);
	}

	public static BaseType gt(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all( fn_args,
			(a, b) -> a.compareTo(b) > 0
		);
	}

	public static BaseType lte(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all(fn_args, (a, b) -> a.compareTo(b) <= 0);
	}

	public static BaseType gte(ValueEnv valueEnv, BaseType[] fn_args){
		return compare_all(fn_args, (a, b) -> a.compareTo(b) >= 0);
	}

	public static BaseType and(ValueEnv valueEnv, BaseType[] fn_args){
		for(var arg : fn_args){
			if(!arg.isTruthy()) return new FalseType();
		}
		return new TrueType();
	}

	public static BaseType or(ValueEnv valueEnv, BaseType[] fn_args){
		for(var arg : fn_args){
			if(arg.isTruthy()) return new TrueType();
		}
		return new FalseType();
	}

	public static BaseType not(ValueEnv valueEnv, BaseType[] fn_args){
		return fn_args[0].isTruthy() ? new FalseType() : new TrueType();
	}


	//TODO: maybe better somewhere else
	private static BaseType reduce_all(
		BaseType[] fn_args,
		BiFunction<Float, Float, Float> reducer
	) throws ArgumentCountMismatchException, TypeMismatchException{
		//TODO: in lisp, (- 4) => -4 , (- 4 1) => 3
		Float result = 0.0f;
		for(int i = 0; i < fn_args.length; i++){
			final var val = lisp_type_to_float(fn_args[i]);
			if(i == 0){
				result = val;
			}else{
				result = reducer.apply(val, result);
			}
		}
		return result.intValue() == result
			? new IntegerType(result.intValue())
			: new FloatType(result);
	}

	private static AtomType<Boolean> compare_all(
		BaseType[] fn_args,
		BiFunction<NumericType, NumericType, Boolean> comparator
	) throws ArgumentCountMismatchException{
		for(int i = 1; i < fn_args.length; i++){
			if(fn_args[i - 1] instanceof NumericType a
			&& fn_args[i] instanceof NumericType b){
				if(!comparator.apply(a, b)) return new FalseType();
			}
		}
		return new TrueType();
	}

	//TODO: this should not be here!
	//TODO: actually use type promotion
	private static float lisp_type_to_float(BaseType lisp_type)
	throws TypeMismatchException{
		return switch(lisp_type){
			case NumericType n -> n.toFloat();
			case ContainerType e when e.isEmpty() -> 0.0f;
			default -> throw new TypeMismatchException(
				NumericType.class, lisp_type
			);
		};
	}



}
