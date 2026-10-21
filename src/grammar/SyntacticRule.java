package grammar;

import tokenization.Token;
import tokenization.TokenType;
import static tokenization.TokenType.*;
import values.Value.SpecialFormValue;

import java.util.HashMap;
import java.util.Map;

//rules to create values from tokens
//and to expand short forms into long forms
public enum SyntacticRule{

	//TODO: these are more like macros no?
	LIST            (PARENS_OPEN,  PARENS_CLOSE,   null),
	LITERAL         (BRACKET_OPEN, BRACKET_CLOSE,  SpecialForm.LITERAL),
	SCOPE           (BRACE_OPEN,   BRACE_CLOSE,    SpecialForm.SCOPE),
//	INSERT          ("$",   null, SpecialForm.INSERT),
//	SPREAD          ("...", null, SpecialForm.SPREAD),
//	LAMBDA_TYPE     (":",   null, SpecialForm.LAMBDA_TYPE),
//	LAMBDA_FUNCTION ("->",  null, SpecialForm.LAMBDA_FUNCTION),
	;

	private final TokenType start;
	private final TokenType end;
	private final SpecialForm expands_to;

	SyntacticRule(TokenType start, TokenType end, SpecialForm expands_to){
		this.start = start;
		this.end = end;
		this.expands_to = expands_to;
	}

	public TokenType start(){ return start; }
	public TokenType end(){ return end; }
	public SpecialForm expands_to(){ return expands_to; }
	public SpecialFormValue to_type(Token token){
		return new SpecialFormValue(token.str(), expands_to);
	}

	// maps for easier and faster matching

	final private static Map<TokenType, SyntacticRule> from_token_type_map;
	final private static Map<TokenType, TokenType> matching_pairs;

	static {
		matching_pairs = new HashMap<>();
		from_token_type_map = new HashMap<>();

		for(final var grammar_rule : values()){
			from_token_type_map.put(
				grammar_rule.start(),
				grammar_rule
			);

			if(grammar_rule.end != null){
				matching_pairs.put(grammar_rule.start, grammar_rule.end);
				matching_pairs.put(grammar_rule.end, grammar_rule.start);
			}
		}
	}

	public static SyntacticRule from_token(Token token){
		return from_token_type_map.get(token.type());
	}

	public static TokenType matching_pair(TokenType token_type){
		return matching_pairs.get(token_type);
	}
}
