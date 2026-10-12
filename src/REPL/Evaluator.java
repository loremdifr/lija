package REPL;

import exceptions.BaseException;
import exceptions.SyntaxErrorException;
import grammar.Operator;
import grammar.ReservedWord;
import namespaces.Core;
import tokenization.Token;
import types.*;

import java.util.ArrayDeque;
import java.util.Deque;

final public class Evaluator{

	// closest thing to a union i could find..
	private sealed interface ResultOrCall permits EvalResult, EvalCall{}
	private record EvalResult(BaseType value) implements ResultOrCall{}
	private record EvalCall(BaseType ast, Env env) implements ResultOrCall{}

	// fields
	static private final Deque<Token> stack_trace;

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
	static public Deque<Token> stack_trace(){
		return stack_trace;
	}

	static public BaseType evaluate(BaseType ast, Env env, Token stack_frame)
	throws BaseException {

		while(true){
			stack_trace.push(stack_frame);

			final var result_or_call = switch(ast){
				case SymbolType s -> new EvalResult(env.get(s));
				case ListType l -> eval_list(l, env);
				default -> new EvalResult(ast);
			};

			stack_trace.pop();

			switch(result_or_call){
				case final EvalResult eval_result -> {
					return eval_result.value();
				}
				case final EvalCall eval_call -> {
					env = eval_call.env;
					ast = eval_call.ast;
				}
			}
		}
	}

	static private ResultOrCall eval_list(ListType list, final Env env){
		if(list.isEmpty()) return new EvalResult(list);

		if(list.getFirst() instanceof OperatorType o){
			return eval_operator(o, list.exceptTheFirstOne(), env);
		}

		// check if the first element is a reserved word
		if(list.getFirst() instanceof ReservedWordType w){
			return eval_reserved_word(w, list.exceptTheFirstOne(), env);
		}

		// for all other lists, we evaluate all members
		list = list.map(l_type -> evaluate(l_type, env, l_type.token()));

		// NOTE: For function invokation, we want the token for where the
		//       function was used, not defined
		final var fn_token = list.token();

		// for core functions we simply apply them
		if(list.getFirst() instanceof FunctionType fn_type){
			final var fn_result = fn_type.apply(
				env,
				fn_token,
				list.exceptTheFirstOne().toArray()
			);
			return new EvalResult(fn_result);
		}

		// for user defined functions, do tco
		if(list.getFirst() instanceof UserFunctionType user_fn){
			final var fn_args = list.exceptTheFirstOne().toArray();
			final var fn_env = new Env(
				user_fn.env(),
				user_fn.params(),
				new ListType(fn_token, fn_args)
			);
			return new EvalCall(user_fn.fn_body(), fn_env);
		}

		return new EvalResult(list);
	}

	static private ResultOrCall eval_operator(
		final OperatorType operator,
		final ListType params,
		final Env env
	){
		return switch(operator.value()){
			case Operator.ADD -> apply_operator(Core::sum, env, operator.token(), params);
			//TODO: probably better to have all of this inside the Operator Enum no?
			//			case ReservedWord.SUBTRACT            -> apply_operator();
			//			case ReservedWord.MULTIPLY            -> apply_operator();
			//			case ReservedWord.DIVIDE              -> apply_operator();
			//			case ReservedWord.MODULO              -> apply_operator();
			//			case ReservedWord.IS_EQUAL            -> apply_operator();
			//			case ReservedWord.IS_NOT_EQUAL        -> apply_operator();
			//			case ReservedWord.IS_LESS             -> apply_operator();
			//			case ReservedWord.IS_LESS_OR_EQUAL    -> apply_operator();
			//			case ReservedWord.IS_GREATER          -> apply_operator();
			//			case ReservedWord.IS_GREATER_OR_EQUAL -> apply_operator();
			//			case ReservedWord.AND                 -> apply_operator();
			//			case ReservedWord.OR                  -> apply_operator();
			//			case ReservedWord.NOT                 -> apply_operator();
			default -> throw new SyntaxErrorException(
				"This is an unimplemented operator, you can't use it. sorry!",
				operator.token().span()
			);
		};
	}

	static private ResultOrCall eval_reserved_word(
		final ReservedWordType reserved_word,
		final ListType params,
		final Env env
	){
		// when it's a list, check if the first item is a reserved word
		return switch(reserved_word.value()){
		 	case ReservedWord.VAR -> {
				defineSymbols(env, params);
				yield new EvalResult(new TrueType(reserved_word.token()));
			}

			case ReservedWord.SCOPE -> make_scope(params, env);

			case ReservedWord.LAMBDA_FUNCTION -> new EvalResult(
				make_user_function(reserved_word, params, env)
			);
			case ReservedWord.FUNCTION -> {
				//TODO: how to make this more strict?
				final var lambda = make_user_function(
					reserved_word, params.exceptTheFirstOne(), env
				);
				final BaseType[] symbol_def = {params.getFirst(), lambda};
				defineSymbols(env, new ListType(reserved_word.token(), symbol_def));
				yield new EvalResult(new TrueType(reserved_word.token()));
			}
			case ReservedWord.DO -> eval_all_and_return_last_one(params, env);
			case ReservedWord.IF -> {
				//TODO: i need to bring here the require_args function from the Core
				if(params.size() < 2){
					throw new SyntaxErrorException(
						"`if` requires at least two arguments (if condition case_true case_false)",
						params.getFirst().token().span()
					);
				}
				final var condition   = params.get(0);
				final var case_true   = params.get(1);
				final var case_false  = params.size() < 2
					? new NullType(params.token())
					: params.get(2);

				if(evaluate(condition, env, reserved_word.token()).isTruthy()){
					yield new EvalCall(case_true, env);
				}else{
					yield new EvalCall(case_false, env);
				}
			}

			default -> throw new SyntaxErrorException(
				"This is an unimplemented reserved keyword, you can't use it. sorry!",
				reserved_word.token().span()
			);
		};
	}

	static private EvalResult apply_operator(
		LambdaFunction operator_fn,
		Env env,
		Token fn_token,
		ListType params
	){
		final var fn_result = operator_fn.call(
			env,
			fn_token,
			params.toArray()
		);
		return new EvalResult(fn_result);
	}

	static private ResultOrCall eval_all_and_return_last_one(
		final ListType list,
		final Env env
	){
		if(list.isEmpty()) return new EvalResult(new NullType(list.token()));
		for(final var type : list.exceptTheLastOne()){
			evaluate(type, env, type.token());
		}
		return new EvalCall(list.getLast(), env);
	}

	static private ResultOrCall make_scope(
		final ListType list,
		final Env env
	){
		//TODO: make_scope should only make the scope
		final var new_env = new Env(env);
		return eval_all_and_return_last_one(list, new_env);
	}

	static private UserFunctionType make_user_function(
		final ReservedWordType reserved_word,
		final ListType list,
		final Env env
	){
		//TODO: require proper amount of params
		final var a = list.get(0);
		final var b = list.get(1);

		if(a instanceof final ListType params
		&& b instanceof final ListType fn_body){
			return new UserFunctionType(
				reserved_word.token(), fn_body, params, env
			);
		}

		throw new SyntaxErrorException(
			"Both arguments of `%s` must be lists.".formatted(reserved_word),
			list.token().span()
		);

	}

	//TODO: should this go somewhere else?
	static private void defineSymbols(
		final Env env,
		final ListType bindings
	) throws BaseException{
		try{
			bindings.toMap().forEach((a, b) -> {
				//TODO: throw when trying to override an already defined symbol!
				//TODO: throw when b does not exist, which happens with odd number of args
				if(a instanceof final SymbolType symbol){
					env.defineSymbol(symbol, evaluate(b, env, symbol.token()));
				}else{
					throw new SyntaxErrorException(
						"This argument should be a Symbol.",
						a.token().span()
					);
				}
			});
		}catch(final IndexOutOfBoundsException e){
			//TODO: ideally we would point to the symbol missing its value
			//      but at this point we've already extracted it into "a" above
			throw new SyntaxErrorException(
				"List of definitions must contain an even number of elements.",
				bindings.token().span()
			);
		}
	}


}
