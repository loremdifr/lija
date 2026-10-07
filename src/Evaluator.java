import exceptions.BaseException;
import exceptions.SyntaxErrorException;
import tokenization.Token;
import types.*;

import java.util.ArrayDeque;
import java.util.Deque;

public class Evaluator{

	// closest thing to a union i could find..
	private sealed interface ResultOrCall permits EvalResult, EvalCall{}
	private record EvalResult(BaseType value) implements ResultOrCall{}
	private record EvalCall(BaseType ast, Env env) implements ResultOrCall{}

	// fields
	private final Deque<Token> stack_trace;

	// constructor
	public Evaluator(){
		this.stack_trace = new ArrayDeque<>();
	}

	// methods
	public BaseType evaluate(BaseType ast, Env env, Token stack_frame)
	throws BaseException {

		while(true){
			stack_trace.push(stack_frame);

			final var result_or_call = switch(ast){
				case final SymbolType s -> new EvalResult(env.get(s));
				case final ListType l   -> eval_list(l, env);
				default 		        -> new EvalResult(ast);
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

	private ResultOrCall eval_list(ListType list, final Env env){
		if(list.isEmpty()) return new EvalResult(list);

		// check if the first element is a reserved word
		final var first_item = list.getFirst();
		if(first_item instanceof ReservedWordType w){
			return eval_reserved_word(w, list.exceptTheFirstOne(), env);
		}

		// for all other lists, we evaluate all members
		list = list.map(l_type -> evaluate(l_type, env, l_type.token()));

		//if the first member is a function, apply it
		if(list.getFirst() instanceof FunctionType fn_type){
			return new EvalResult(fn_type.apply(
				env,
				list.token(), // we want the token where it was used, not defined
				list.exceptTheFirstOne().toArray()
			));
		}

		//if the first member is a function, apply it
		if(list.getFirst() instanceof UserFunctionType user_fn){
			//TODO: I guess i need to bind the args or something..?
			final var fn_args = list.exceptTheFirstOne().toArray();
			return new EvalCall(
				user_fn.fn_body(),
				new Env(
					user_fn.env(),
					user_fn.params(),
					new ListType(
						list.token(), // we want the token where it was used, not defined
						fn_args
					)
				)
			);
		}

		return new EvalResult(list);
	}

	private ResultOrCall eval_reserved_word(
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

			case ReservedWord.SCOPE -> {
				//TODO: throw when wrong number of args?
				//TODO: throw when both are not lists?
				final var new_env  = new Env(env);
				final var bindings = params.get(0);
				final var result   = params.get(1);

				//define bindings in the new scope
				if(bindings instanceof ListType b){
					defineSymbols(new_env, b);
				}
				yield new EvalCall(result, new_env);
			}

			case ReservedWord.LAMBDA -> new EvalResult(
				make_user_function(reserved_word, params, env)
			);
			case ReservedWord.FUNC -> {
				//TODO: how to make this more strict?
				final var lambda = make_user_function(
					reserved_word, params.exceptTheFirstOne(), env
				);
				final BaseType[] symbol_def = {params.getFirst(), lambda};
				defineSymbols(env, new ListType(reserved_word.token(), symbol_def));
				yield new EvalResult(new TrueType(reserved_word.token()));
			}
			case ReservedWord.DO -> {
				// evaluate all params and return the last one
				if(params.isEmpty()) yield new EvalResult(new NullType(params.token()));
				for(final var type : params.exceptTheLastOne()){
					evaluate(type, env, type.token());
				}
				yield new EvalCall(params.getLast(), env);
			}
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

	private UserFunctionType make_user_function(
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
	private void defineSymbols(
		final Env env,
		final ListType bindings
	) throws BaseException{
		try{
			bindings.toMap().forEach((a, b) -> {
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

	public Deque<Token> stack_trace(){
		return stack_trace;
	}

}
