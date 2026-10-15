package REPL;

import exceptions.ArgumentCountMismatchException;
import exceptions.ArgumentMismatchException;
import exceptions.BaseException;
import exceptions.SyntaxErrorException;
import grammar.Operator;
import grammar.SpecialForm;
import tokenization.SourceSpan;
import values.*;
import values.Value.*;

import java.util.ArrayDeque;
import java.util.Deque;

final public class Evaluator{

	// closest thing to a union i could find..
	private sealed interface ResultOrCall permits EvalResult, EvalCall{}
	private record EvalResult(Value value) implements ResultOrCall{}
	private record EvalCall(Value ast, ValueEnv val_env) implements ResultOrCall{}

	// fields
	static private final Deque<SourceSpan> stack_trace;

	// constructor
	static {
		stack_trace = new ArrayDeque<>();
	}

	private Evaluator(){
		throw new UnsupportedOperationException(
			"this class is static no need to instantiate."
		);
	}

	// methods
	static public SourceSpan top_stack_frame(){
		return stack_trace.getFirst();
	}
	static public Deque<SourceSpan> stack_trace(){
		return stack_trace;
	}

	static public Value evaluate(
		Value ast,
		ValueEnv val_env
	) throws BaseException {

		while(true){
			push_stack_frame(ast);

			final var result_or_call = switch(ast){
				case SymbolValue s -> new EvalResult(val_env.get_symbol(s));
				case ListValue l -> eval_list(l, val_env);
				default -> new EvalResult(ast);
			};

			stack_trace.pop();

			switch(result_or_call){
				case final EvalResult eval_result -> {
					return eval_result.value();
				}
				case final EvalCall eval_call -> {
					val_env = eval_call.val_env;
					ast = eval_call.ast;
				}
			}
		}
	}

	static private void push_stack_frame(Value ast){
		//TODO: try catch
		final var frame = Reader.get_source_span(ast);
		stack_trace.push(frame);

	}

	static private ResultOrCall eval_list(ListValue list, final ValueEnv val_env){
		if(list.isEmpty()) return new EvalResult(list);

		// check if the first element is a reserved word
		if(list.getFirst() instanceof SpecialFormValue w){
			return eval_reserved_word(w, list.exceptTheFirstOne(), val_env);
		}

		// NOTE: this is used to know the original symbol the function
		//       comes from, in case it throws later
		final var first_before_eval = list.getFirst();

		// for all other lists, we evaluate all members
		list = list.map(l_type -> evaluate(l_type, val_env));

		// NOTE: For function invokation, we want the token for where the
		//       function was used, not defined
//		final var fn_token = list.token();

		var evaled_first_el = list.getFirst();

		// operators are applied just like functions, after the params are evaluated
		if(evaled_first_el instanceof OperatorValue o){
			evaled_first_el = Operator.to_function_type(o.value());
		}


		// for core functions we simply apply them
		if(evaled_first_el instanceof FunctionValue fn_type){
			try{
				final var fn_result = fn_type.apply(
					val_env,
					list.exceptTheFirstOne().toArray()
				);
				return new EvalResult(fn_result);
			}catch(ArgumentCountMismatchException e){
				//rethrow with binding name applied if exists
				throw (first_before_eval instanceof SymbolValue s)
					? new ArgumentCountMismatchException(s.value(), e)
					: e;
			}catch(ArgumentMismatchException e){
				//rethrow with binding name applied if exists
				throw (first_before_eval instanceof SymbolValue s)
					? new ArgumentMismatchException(s.value(), e)
					: e;
			}
		}

		// for user defined functions, do tco
		if(list.getFirst() instanceof UserFunctionValue user_fn){
			final var fn_args = list.exceptTheFirstOne().toArray();
			final var fn_env = new ValueEnv(
				user_fn.value_env(),
				user_fn.params(),
				new ListValue(fn_args)
			);
			return new EvalCall(user_fn.fn_body(), fn_env);
		}

		return new EvalResult(list);
	}

	static private ResultOrCall eval_reserved_word(
		final SpecialFormValue reserved_word,
		final ListValue params,
		final ValueEnv val_env
	){
		// when it's a list, check if the first item is a reserved word
		return switch(reserved_word.value()){
		 	case SpecialForm.VAR -> {
				defineSymbols(val_env, params);
				yield new EvalResult(new BoolValue(true));
			}

			case SpecialForm.SCOPE -> make_scope(params, val_env);

			case SpecialForm.LAMBDA_FUNCTION -> new EvalResult(
				make_user_function(reserved_word, params, val_env)
			);
			case SpecialForm.FUNCTION -> {
				//TODO: how to make this more strict?
				final var lambda = make_user_function(
					reserved_word, params.exceptTheFirstOne(), val_env
				);
				final Value[] symbol_def = {params.getFirst(), lambda};
				defineSymbols(val_env, new ListValue(symbol_def));
				yield new EvalResult(new BoolValue(true));
			}
			case SpecialForm.DO -> eval_all_and_return_last_one(params, val_env);
			case SpecialForm.IF -> {
				//TODO: i need to bring here the require_args function from the Core
				if(params.size() < 2){
					throw new SyntaxErrorException(
						"`if` requires at least two arguments"
						//TODO: add hints?
					);
				}
				final var condition   = params.get(0);
				final var case_true   = params.get(1);
				final var case_false  = params.size() < 2
					? new NullValue() : params.get(2);

				//TODO: figure this one out!
//				if(evaluate(condition, val_env).isTruthy()){
//					yield new EvalCall(case_true, val_env);
//				}else{
//					yield new EvalCall(case_false, val_env);
//				}
				yield new EvalCall(case_false, val_env);
			}

			default -> throw new SyntaxErrorException(
				"This is an unimplemented reserved keyword, you can't use it. sorry!"
			);
		};
	}

	static private ResultOrCall eval_all_and_return_last_one(
		final ListValue list,
		final ValueEnv val_env
	){
		if(list.isEmpty()) return new EvalResult(new NullValue());
		for(final var type : list.exceptTheLastOne()){
			evaluate(type, val_env);
		}
		return new EvalCall(list.getLast(), val_env);
	}

	static private ResultOrCall make_scope(
		final ListValue list,
		final ValueEnv val_env
	){
		//TODO: make_scope should only make the scope
		final var new_env = new ValueEnv(val_env);
		return eval_all_and_return_last_one(list, new_env);
	}

	static private UserFunctionValue make_user_function(
		final SpecialFormValue reserved_word,
		final ListValue list,
		final ValueEnv val_env
	){
		//TODO: require proper amount of params
		final var a = list.get(0);
		final var b = list.get(1);

		if(a instanceof final ListValue params
		&& b instanceof final ListValue fn_body){
			return new UserFunctionValue(
				fn_body, params, val_env
			);
		}

		throw new SyntaxErrorException(
			"Both arguments of `%s` must be lists.".formatted(reserved_word)
		);

	}

	//TODO: should this go somewhere else?
	static private void defineSymbols(
		final ValueEnv val_env,
		final ListValue bindings
	) throws BaseException{
		try{
			bindings.toMap().forEach((a, b) -> {
				//TODO: throw when trying to override an already defined symbol!
				//TODO: throw when b does not exist, which happens with odd number of args
				if(a instanceof final SymbolValue symbol){
					val_env.define_symbol(symbol, evaluate(b, val_env));
				}else{
					throw new SyntaxErrorException(
						"This argument should be a Symbol."
					);
				}
			});
		}catch(final IndexOutOfBoundsException e){
			//TODO: ideally we would point to the symbol missing its value
			//      but at this point we've already extracted it into "a" above
			throw new SyntaxErrorException(
				"List of definitions must contain an even number of elements."
			);
		}
	}


}
