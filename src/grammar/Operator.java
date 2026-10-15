package grammar;

import REPL.ValueEnv;
import etc.ContainerType;
import etc.FunctionSignature;
import etc.LambdaFunction;
import etc.NumericType;
import exceptions.ArgumentCountMismatchException;
import exceptions.TypeMismatchException;
import values.*;
import values.Value.*;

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
	final private static Map<Operator, FunctionValue> to_function_type;

	static {
		from_string_map = new HashMap<>();
		to_function_type = new HashMap<>();
		for(final var operator : values()){
			from_string_map.put(operator.symbol(), operator);
			from_string_map.put(operator.expands_to(), operator);

			//construct all the function types
			//TODO: dynamic dispatch
			to_function_type.put(operator, new FunctionValue(
				operator.function,

				//TODO: variadic args for now, specialize later?
				new FunctionSignature(
					new ArrayList<>(),
					Value.class,
					Value.class
				)

			));
		}
	}

	public static Operator from_string(String str){
		return from_string_map.get(str);
	}

	public static FunctionValue to_function_type(Operator op){
		return to_function_type.get(op);
	}

	private static Value add(ValueEnv valueEnv, Value[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry + val
		);
	}

	private static Value sub(ValueEnv valueEnv, Value[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry - val
		);
	}

	private static Value mul(ValueEnv valueEnv, Value[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry * val
		);
	}

	private static Value div(ValueEnv valueEnv, Value[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry / val
		);
	}

	private static Value mod(ValueEnv valueEnv, Value[] fn_args){
		return reduce_all(fn_args, (val, curry) -> curry % val
		);
	}

	public static Value eq(ValueEnv valueEnv, Value[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) == 0
		);
	}

	public static Value neq(ValueEnv valueEnv, Value[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) != 0
		);
	}

	public static Value lt(ValueEnv valueEnv, Value[] fn_args){
		return compare_all(fn_args,
			(a, b) -> a.compareTo(b) < 0
		);
	}

	public static Value gt(ValueEnv valueEnv, Value[] fn_args){
		return compare_all( fn_args,
			(a, b) -> a.compareTo(b) > 0
		);
	}

	public static Value lte(ValueEnv valueEnv, Value[] fn_args){
		return compare_all(fn_args, (a, b) -> a.compareTo(b) <= 0);
	}

	public static Value gte(ValueEnv valueEnv, Value[] fn_args){
		return compare_all(fn_args, (a, b) -> a.compareTo(b) >= 0);
	}

	public static Value and(ValueEnv valueEnv, Value[] fn_args){
		for(var arg : fn_args){
			if(!TypePromotion.is_truthy(arg)) return new BoolValue(false);
		}
		return new BoolValue(true);
	}

	public static Value or(ValueEnv valueEnv, Value[] fn_args){
		for(var arg : fn_args){
			if(TypePromotion.is_truthy(arg)) return new BoolValue(true);
		}
		return new BoolValue(false);
	}

	public static Value not(ValueEnv valueEnv, Value[] fn_args){
		return new BoolValue(!TypePromotion.is_truthy(fn_args[0]));
	}


	//TODO: maybe better somewhere else
	private static Value reduce_all(
		Value[] fn_args,
		BiFunction<Float, Float, Float> reducer
	) throws ArgumentCountMismatchException, TypeMismatchException{
		//TODO: in lisp, (- 4) => -4 , (- 4 1) => 3
		Float result = 0.0f;
		for(int i = 0; i < fn_args.length; i++){
			final var val = TypePromotion.type_to_float(fn_args[i]);
			if(i == 0){
				result = val;
			}else{
				result = reducer.apply(val, result);
			}
		}
		return result.intValue() == result
			? new IntValue(result.intValue())
			: new FloatValue(result);
	}

	//TODO: rethink this whole thing
	private static BoolValue compare_all(
		Value[] fn_args,
		BiFunction<NumericType, NumericType, Boolean> comparator
	) throws ArgumentCountMismatchException{
		for(int i = 1; i < fn_args.length; i++){
//			if(fn_args[i - 1] instanceof NumericType a
//			&& fn_args[i] instanceof NumericType b){
//				if(!comparator.apply(a, b)) return new BoolValue(false);
//			}
		}
		return new BoolValue(true);
	}





}
