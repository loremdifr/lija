import exceptions.MissingCloseParensException;
import exceptions.SyntaxErrorException;
import tokenization.Lexer;
import tokenization.Token;
import tokenization.TokenType;
import types.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Reader{

	private List<Token> tokens;
	private int token_index;

	public Reader(){
		this.token_index = 0;
		this.tokens = new ArrayList<>();
	}

	public ArrayList<LispType> readString(String str){
		token_index = 0;
		tokens      = new Lexer(str).tokenize();

		//parse tokens
		var types_list = new ArrayList<LispType>();
		while(token_index < tokens.size()){
			types_list.add(read_form());
		}
		return types_list;
	}

	private Token next(){
		return tokens.get(token_index++);
	}

	private Token peek(){
		return tokens.get(token_index);
	}

	private Token prev(){
		return tokens.get(Math.max(0, token_index-1));
	}

	private LispType read_form() throws SyntaxErrorException{
		var curr_token = this.peek();
		if(curr_token.type() == TokenType.OPEN_PARENS){
			return this.read_list();
		}
		return this.read_atom();
	}

	private LispListType read_list() throws SyntaxErrorException{
		this.next(); //skip open parens
		var list = new LispListType(this.peek());
		while(true){
			if(this.token_index >= tokens.size()){
				throw new MissingCloseParensException(
					this.prev().from(), this.prev().to()
				);
			}
			if(this.peek().type() == TokenType.CLOSE_PARENS){
				this.next(); //skip close parens
				break;
			}
			var result = this.read_form();
			list.push(result);
		}
		return list;
	}

	private LispType read_atom(){
		final var curr_token = this.next();
		var token_str = curr_token.str();

		return switch(token_str){
			case "nil"   -> new LispNullType(curr_token);
			case "true"  -> new LispTrueType(curr_token);
			case "false" -> new LispFalseType(curr_token);
			//TODO: can we infer these automatically somehow?
			case "var"   -> new LispReservedWordType(curr_token, ReservedWord.VAR);
			case "scope" -> new LispReservedWordType(curr_token, ReservedWord.SCOPE);
			case "func"  -> new LispReservedWordType(curr_token, ReservedWord.FUNC);
			case "do"    -> new LispReservedWordType(curr_token, ReservedWord.DO);
			case "if"    -> new LispReservedWordType(curr_token, ReservedWord.IF);
			/////////
			case String s when isInteger(s) -> new LispIntegerType(curr_token);
			case String s when isFloat(s)   -> new LispFloatType(curr_token);
			case String s when isString(s)  -> new LispStringType(curr_token);
			default -> new LispSymbolType(curr_token);
		};
	}

	static private boolean isInteger(String text){
		final var valid_chars = Set.of(
			'0','1','2','3','4','5','6','7','8','9'
		);
		for(int i = 0; i < text.length(); i++){
			var curr_char = text.charAt(i);
			if(!valid_chars.contains(curr_char)) return false;
		}
		return true;
	}

	private boolean isFloat(String text){
		final var valid_chars = Set.of(
			'0','1','2','3','4','5','6','7','8','9', '.'
		);
		for(int i = 0; i < text.length(); i++){
			var curr_char = text.charAt(i);
			if(!valid_chars.contains(curr_char)) return false;
		}
		return true;
	}

	private boolean isString(String text){
		if(text.charAt(0) != '"') return false;
		if(text.charAt(text.length() - 1) != '"') return false;
		//TODO: unescaped double quotes inside become a syntax error..?
		return true;
	}

	private boolean isSymbol(String text){
		//TODO:
		return false;
	}

	private boolean isVector(String text){
		//TODO:
		return false;
	}

}
