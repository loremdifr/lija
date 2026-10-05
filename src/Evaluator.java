import exceptions.BaseException;
import exceptions.SyntaxErrorException;
import exceptions.TypeMismatchException;
import tokenization.Token;
import types.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Evaluator{

	private final Stack<Token> stack_trace;

	public Evaluator(){
		this.stack_trace = new Stack<>();
	}

	public BaseType evaluate(
		BaseType lisp_type,
		Env env,
		Token stack_frame
	) throws BaseException{

		stack_trace.push(stack_frame);
		final var result = eval(lisp_type, env);
		stack_trace.pop();
		return result;
	}

	private BaseType eval(BaseType lisp_type, Env env){
		return switch(lisp_type){
			case SymbolType s -> env.get(s);
			case ListType l when l.isEmpty() -> l;
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.VAR -> {
				defineSymbols(env, l.exceptTheFirstOne());
				yield new TrueType(l.token());

			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.SCOPE -> {
				final var new_env  = new Env(env);
				final var bindings = l.get(1);
				final var result   = l.get(2);

				//define bindings in the new scope
				if(bindings instanceof ListType b){
					defineSymbols(new_env, b);
				}
				yield evaluate(result, new_env, l.token());
				//TODO: throw when wrong number of args?
				//TODO: throw when both are not lists?
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.FUNC -> {
				final var a = l.get(1);
				final var b = l.get(2);

				if(a instanceof ListType params
				&& b instanceof ListType fn_body){
					yield new FunctionType(
						l.token(),
						(fn_env, token, fn_args) -> evaluate(
							fn_body,
							new Env(fn_env, params, new ListType(token, fn_args)),
							l.token()
						)
					);
				}
				throw new SyntaxErrorException(
					"Both arguments of `func` must be lists.",
					l.token().span()
				);

			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.DO -> {
				// evaluate all params in the list and return the last one
				final var params_list = l.exceptTheFirstOne();
				if(params_list.isEmpty()) yield new NullType(l.token());
				for(var type : params_list.exceptTheLastOne()){
					evaluate(type, env, type.token());
				}
				yield evaluate(params_list.getLast(), env, w.token());
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.IF -> {
				final var params_list = l.exceptTheFirstOne();
				if(params_list.size() < 2){
					throw new SyntaxErrorException(
						"`if` requires at least two arguments (if condition case_true case_false)",
						l.getFirst().token().span()
					);
				}
				final var condition   = params_list.get(0);
				final var case_true   = params_list.get(1);
				final var case_false  = params_list.size() < 2
					? new NullType(params_list.token())
					: params_list.get(2);

				if(isTruthy(evaluate(condition, env, w.token()))){
					yield evaluate(case_true, env, w.token());
				}else{
					yield evaluate(case_false, env, w.token());
				}
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w -> {
				throw new SyntaxErrorException(
					"This is an unimplemented reserved keyword, you can't use it. sorry!",
					w.token().span()
				);
			}
			case ListType l -> {
				//evaluate all members
				l = l.map(l_type -> evaluate(l_type, env, l_type.token()));
				//if the first one is a function apply it
				if(l.getFirst() instanceof FunctionType first){
					yield first.apply(
						env,
						l.token(), // we want the token where it was used, not defined
						l.exceptTheFirstOne().toArray()
					);
				}
				yield l;
			}
			default -> lisp_type;
		};
	}


	private boolean isTruthy(BaseType lisp_type){
		return switch(lisp_type){
			case FalseType _   -> false;
			case NullType _    -> false;
			case ListType l    -> !l.isEmpty();
			case IntegerType i -> i.value() != 0;
			case FloatType f   -> f.value() != 0.0;
			case StringType s  -> !s.value().isEmpty();
			default                -> true;
		};
	}

	//TODO: should this go somewhere else?
	private void defineSymbols(
		Env env,
		ListType bindings
	) throws BaseException{
		try{
			bindings.toMap().forEach((a, b) -> {
				//TODO: throw when b does not exist, which happens with odd number of args
				if(a instanceof SymbolType symbol){
					env.defineSymbol(symbol, evaluate(b, env, symbol.token()));
				}else{
					throw new SyntaxErrorException(
						"This argument should be a Symbol.",
						a.token().span()
					);
				}
			});

		}catch(SyntaxErrorException e){ throw e;
		}catch(IndexOutOfBoundsException e){
			//TODO: ideally we would point to the symbol missing its value
			//      but at this point we've already extracted it into "a" above
			throw new SyntaxErrorException(
				"List of definitions must contain an even number of elements.",
				bindings.token().span()
			);
		}
	}

	public List<Token> stack_trace(){
		return stack_trace;
	}

}
