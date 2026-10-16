package REPL;

import exceptions.InvalidSymbolException;
import grammar.Operator;
import grammar.SpecialForm;
import grammar.TypePromotion;
import types.Type;
import types.Type.*;
import values.*;
import values.Value.*;

public final class TypeChecker{

	static public Value check(Value value, Env env)
	throws InvalidSymbolException{
		final var inferred_type = switch(value){
			//Primitives
			case StringValue _ -> Primitive.STRING;
			case BoolValue _   -> Primitive.BOOL;
			case CharValue _   -> Primitive.CHAR;
			case FloatValue _  -> Primitive.FLOAT;
			case IntValue _    -> Primitive.INT;
			case NullValue _   -> Primitive.VOID;
			case TypeValue _   -> Primitive.KIND;

			//Symbols
			case SymbolValue s -> check(env.get_symbol(s.value()), env);

			//etc
			case FunctionValue f      -> check_function(f, env);
			case OperatorValue o      -> check_operator(o, env);
			case UserFunctionValue uf -> check_user_function(uf, env);
			case SpecialFormValue sf  -> check_special_form(sf, env);
			case ListValue l          -> check_list(l, env);
		};

		//TODO: do something with the inferred_type!

		return value;
	}

	static private Type check_special_form(SpecialFormValue form, Env env){
		//TODO:
		return new SyntaxType();
	}

	static private Type check_operator(OperatorValue operator, Env env){
		//TODO:
		return new SyntaxType();
	}

	static private Type check_function(FunctionValue fun, Env env){
		//TODO:
		return new FunctionType();
	}

	static private Type check_user_function(UserFunctionValue userfun, Env env){
		//TODO:
		return new FunctionType();
	}

	static private Type check_list(ListValue list, Env env){
		//TODO:
		return new ListType();
	}


	//TODO: always check with promotes_to first?
	static private Type common_type_between(Type a, Type b){
		if(a.equals(b)) return a;
		if(TypePromotion.promotes_to(a, b)) return b;
		if(TypePromotion.promotes_to(b, a)) return a;
		return Primitive.ANY;
	}

	static private boolean is_subtype_of(Type child, Type parent){
		if(child.equals(parent)) return true;
		if(parent == Primitive.ANY) return true;
//		if(child == Primitive.NOTHING) return true; //TODO: nothing or never?
		return false;
	}

}
