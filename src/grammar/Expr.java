package grammar;

import exceptions.InvalidSymbolException;
import types.*;
import types.Type.*;
import values.*;
import values.Value.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final public class Expr{

	static public final Set<String> digits;
	static public final Set<String> letters;
	static public final Set<String> alphanum;
	static public final Set<String> whitespaces;

 	static public final String[] DIGITS;
 	static public final String[] LETTERS;
 	static public final String[] ALPHANUM;
 	static public final String[] WHITESPACES;

	static {
		whitespaces = Set.of(" ", "\t", "\n", "\r", "\f");
		digits = Set.of("0","1","2","3","4","5","6","7","8","9");

		var tmp_letters = new HashSet<String>();
		for(
			int codepoint = 0;
			codepoint <= Character.MAX_CODE_POINT;
			codepoint++
		){
			if(codepoint >= 'a' && codepoint <= 'z'){
				tmp_letters.add(Character.toString(codepoint));
			}
//			if(Character.isLetter(codepoint)){
//				tmp_letters.add(Character.toString(codepoint));
//			}
//			if(Character.isAlphabetic(codepoint))
//			|| Character.isEmojiPresentation(codepoint)){
//				tmp_letters.add(Character.toString(codepoint));
//			}
		}
		tmp_letters.add("_");
		tmp_letters.add("."); //TODO: allowed dot until we add proper modules!

		var tmp_alphanum = new HashSet<>(tmp_letters);
		tmp_alphanum.addAll(digits);

		letters = Collections.unmodifiableSet(tmp_letters);
		alphanum = Collections.unmodifiableSet(tmp_alphanum);

		DIGITS      = Expr.digits.toArray(String[]::new);
		LETTERS     = Expr.letters.toArray(String[]::new);
		ALPHANUM    = Expr.alphanum.toArray(String[]::new);
		WHITESPACES = Expr.whitespaces.toArray(String[]::new);
	}

	private Expr(){ throw new UnsupportedOperationException(); }

	static Type of(Value value){
		return switch(value){
			case TypeValue _		  -> Primitive.KIND;
			case CharValue _          -> Primitive.CHAR;
			case BoolValue _          -> Primitive.BOOL;
			case SymbolValue _        -> Primitive.SYMBOL;
			case NullValue _          -> Primitive.VOID;
			case IntValue _           -> Primitive.INT;
			case FloatValue _         -> Primitive.FLOAT;
			case StringValue _        -> Primitive.STRING;
			case FunctionValue f      -> new FunctionType(); //TODO:
			case UserFunctionValue _  -> new FunctionType(); //TODO:
			case ListValue l          -> new ListType(); //TODO:
			case OperatorValue _      -> new SyntaxType(); //TODO:
			case SpecialFormValue _   -> new SyntaxType(); //TOOD:
		};
	}

	static Type string_to_type(String str){
		//TODO: need to build a map here,
		// because i want the reverse to be consistent
		return switch(str){
			case "int"   -> Primitive.INT;
			case "float" -> Primitive.FLOAT;
			case "bool"  -> Primitive.BOOL;
			case "void"  -> Primitive.VOID;
			default      -> null;
		};
	}

	public static String type_to_string(Type type){
		return switch(type){
			case Primitive.INT   -> "int";
			case Primitive.FLOAT -> "float";
			case Primitive.BOOL  -> "bool";
			case Primitive.VOID  -> "void";
			default      -> null;
		};
	}

	// static

	public static Value string_to_value(String str)
	throws InvalidSymbolException{
		// try special forms
		final var special_form = SpecialForm.from_string(str);
		if(special_form != null){
			 return new SpecialFormValue(str, special_form);
		}

		// try operators
		final var operator = Operator.from_string(str);
		if(operator != null){
			 return new OperatorValue(str, operator);
		}

		// try types
		final var type = string_to_type(str);
		if(type != null){
			 return new TypeValue(str, type);
		}

		return switch(str){
			case "null"  -> new NullValue();
			case "true"  -> new BoolValue(true);
			case "false" -> new BoolValue(false);
			case String s when is_int(s)    -> new IntValue(str);
			case String s when is_float(s)  -> new FloatValue(str);
			case String s when is_string(s) -> new StringValue(str);
			case String s when is_symbol(s) -> new SymbolValue(str);
			default -> throw new InvalidSymbolException();
		};
	}

	public static String value_to_string(Value value){
		return switch(value){
			case TypeValue t 		  -> t.value().toString(); //TODO:
			case CharValue c          -> ""+c.value();
			case BoolValue b          -> ""+b.value();
			case SymbolValue s        -> s.value();
			case NullValue _          -> "null";
			case IntValue i           -> ""+i.value();
			case FloatValue f         -> ""+f.value();
			case FunctionValue f      -> f.signature().toString();
			case OperatorValue o      -> o.value().symbol();
			case SpecialFormValue sf  -> sf.value().getExpectedToken();
			case StringValue str      -> StringValue.escape(str.value());
			case UserFunctionValue _  -> SpecialForm.FUNCTION.toString();
			case ListValue l          -> {
				final var strings = new ArrayList<String>();
				for(Value lisp_type : l.values()){
					strings.add(value_to_string(lisp_type));
				}
				final var str = String.join(" ", strings);
				yield "("+str+")";
			}
		};
	}

	public static String value_to_source(Value value){
		return switch(value){
			case StringValue str -> "\"%s\"".formatted(
				StringValue.escape(str.value())
			);
			default -> value_to_string(value);
		};
	}

	public static String value_to_print(Value value){
		return switch(value){
			case StringValue str -> str.value();
			default -> value_to_string(value);
		};
	}

	static private boolean is_int(String text){
		final int text_size = text.length();
		for(int i = 0; i < text_size; i++){
			final var curr_char = text.substring(i, i+1);
			if(!digits.contains(curr_char)){
				//first char can be a "-", but only if there are more chars!
				if(i == 0 && text_size > 1 && curr_char.equals("-")) continue;
				return false;
			}
		}
		return true;
	}

	static private boolean is_float(String text){
		final int text_size = text.length();
		boolean dot_found = false;
		for(int i = 0; i < text_size; i++){
			final var curr_char = text.substring(i, i+1);
			if(!digits.contains(curr_char)){
				//first char can be a "-", but cannot be the only one!
				if(i == 0 && text_size > 1 && curr_char.equals("-")) continue;

				//there should only ever be one "."
				if(curr_char.equals(".") && !dot_found){
					dot_found = true;
					continue;
				}

				//an "f" at the end is allowed, and ignored
				if(i == text_size-1
				&& curr_char.equalsIgnoreCase("f")){
					continue;
				}

				return false;
			}
		}
		return true;
	}

	static private boolean is_string(String text){
		if(text.charAt(0) != '"') return false;
		if(text.charAt(text.length() - 1) != '"') return false;
		//TODO: unescaped double quotes inside become a syntax error..?
		return true;
	}

	static private boolean is_symbol(String text){
		for(int i = 0; i < text.length(); i++){
			final var curr_char = text.substring(i, i+1);
			if(!letters.contains(curr_char)){
				//numbers can appear in symbols after the first one
				if(i > 0 && digits.contains(curr_char)) continue;
				return false;
			}
		}
		return true;
	}

}
