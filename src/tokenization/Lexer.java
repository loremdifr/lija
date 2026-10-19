package tokenization;

import exceptions.MissingCloseDoubleQuoteException;
import exceptions.MissingCloseSingleQuoteException;
import grammar.LexicalRule;

import java.util.*;

public class Lexer{

	//TODO: use LexicalRules instead
//	private enum State {
//		START,
//		IN_SYMBOL,
//		IN_CHAR,
//		IN_STRING,
//		IN_COMMENTS,
//	}

//	private State state;
	private LexicalRule current_rule;
	final private ArrayList<String> lines;

	//tokens
	final private StringBuilder buffer; //content of the currently parsed token
	final private ArrayList<Token> tokens;

	private int current_line;
	private int curr_pos;
	private int token_line;
	private int token_pos;

	// this is only for the tokens being output from here,
	// so that the repl can store the lines and append new asts
	// TODO: probably not ideal
	private final int token_line_offset;

	//TODO: these sets of symbols are all over the code
	//TODO: these should be grabbable from GrammarRules now!
//	final private Set<Character> delimiters = Set.of(
//		'\t', '\r', '\n', ' ', '[', ']', '(', ')', '\'', ',',
//		'"', ';', '{', '}', '-', '/', '+', '*', '%', '!', '&', '^'
//	);

	public Lexer(String input, int token_line_offset){

		this.token_line_offset = token_line_offset;
		this.lines = new ArrayList<>(
			Arrays.stream(input.split("\n")).toList()
		);
		this.current_line = 0;
		this.curr_pos     = 0;
		this.token_line   = 0;
		this.token_pos    = 0;
		this.state        = null; // State.START;
		this.buffer       = new StringBuilder();
		this.tokens       = new ArrayList<>();

		//TODO: we want commas and semicolons to be optional,
		//      but when they're used they're checked:
		//      (1 2 3 4 5) <- valid
		//      (1, 2, 3, 4, 5) (1, 2, 3, 4, 5,) <- valid
		//      (1, 2, 4 5 6) (1,, 2, 3,4,5) <- invalid
		//      semicolons are only allowed inside scopes, and follow the same rules:
		//      { 1; 2; 3; } { 1 2 3} { 1; 2; 3} <- all valid
		//      { 1; 2 3} {1 2; 3} { 1 ;; 2 3} <- all invalid
	}

	private SourceSpan get_span_from_buffer(){
		return new SourceSpan(
			new SourcePos(token_line + token_line_offset, token_pos),
			new SourcePos(current_line + token_line_offset, curr_pos)
		);
	}

	private void submit_buffer(Token token){
		if(buffer.isEmpty()) return;

		if(token.type() != TokenType.COMMENT_BLOCK
		&& token.type() != TokenType.COMMENT_LINE
		&& token.type() != TokenType.COMMENT_FORM
		&& token.type() != TokenType.WHITESPACE){
			tokens.add(token);
		}

		buffer.setLength(0); //Reset buffer
		token_line = current_line;
		token_pos = curr_pos;
	}

	//TODO: re-merge both submit_buffer
	private void submit_buffer(TokenType token_type){
		submit_buffer(new Token(
			buffer.toString(),
			token_type,
			get_span_from_buffer()
		));
	}

	private void tokenize_line(String line){
		var length = line.length();
		while(curr_pos < length){

			//TODO: this should be by codepoint instead
//			var prev_char = (curr_pos - 1 < 0) ? ' ' : line.charAt(curr_pos - 1);
//			var curr_char = line.charAt(curr_pos);
//			var next_char = (curr_pos < length - 1)
//				? line.charAt(curr_pos + 1) : ' ';


			switch(this.state){
				case null -> {
					buffer.append(curr_char);
					curr_pos++;
					current_rule = LexicalRule.by_starting_string(line, curr_pos);

					//should the buffer be submitted immediately?
					if(current_rule.is_single_symbol()){
						submit_buffer(current_rule.produces());
						current_rule = null;
					}

//					switch(curr_char){
//						//TODO: reference grammar rules instead
//						case '\t','\f','\n','\r',' ' ->
//							submit_buffer(TokenType.WHITESPACE);
//						case ',',';' -> submit_buffer(TokenType.SEPARATOR);
//						case '(' -> submit_buffer(TokenType.PARENS_OPEN);
//						case ')' -> submit_buffer(TokenType.PARENS_CLOSE);
//						case '[' -> submit_buffer(TokenType.BRACKET_OPEN);
//						case ']' -> submit_buffer(TokenType.BRACKET_CLOSE);
//						case '{' -> submit_buffer(TokenType.BRACE_OPEN);
//						case '}' -> submit_buffer(TokenType.BRACE_CLOSE);
//
//						case '"'  -> state = State.IN_STRING;
//						case '\'' -> state = State.IN_CHAR;
//						case '/'  -> state = (next_char == '/')
//							? State.IN_COMMENTS : State.IN_SYMBOL;
//						default   -> state = State.IN_SYMBOL;
//					}
				}

				case IN_SYMBOL -> {
					if(this.delimiters.contains(curr_char)){
						this.submit_buffer(TokenType.SYMBOL);
						state = State.START;
					}else{
						buffer.append(curr_char);
						curr_pos++;
					}
				}

				case IN_CHAR -> {
					buffer.append(curr_char);
					curr_pos++;
					if(curr_char == '\'' && prev_char != '\\'){
						this.submit_buffer(TokenType.CHAR);
						this.state = State.START;
					}
				}

				case IN_STRING -> {
					buffer.append(curr_char);
					curr_pos++;
					if(curr_char == '"' && prev_char != '\\'){
						this.submit_buffer(TokenType.STRING);
						this.state = State.START;
					}
				}

				case IN_COMMENTS -> {
					if(curr_char == '\n'){
						this.submit_buffer(TokenType.COMMENT);
						this.state = State.START;
					}else{
						buffer.append(curr_char);
						curr_pos++;
					}
				}
			}
		}
	}

	public ArrayList<Token> tokenize() throws IllegalArgumentException{
		tokens.clear();

		while(!lines.isEmpty()){
			curr_pos = 0;
			token_line = current_line;
			token_pos = curr_pos;

			// NOTE: the linebreak got eaten by the split, so we add it back
			//       because we use it to stop a comment!
			final var line = lines.removeFirst() + '\n';
			tokenize_line(line);
			current_line++;
		}


		final var last_span = new SourceSpan(
			new SourcePos(token_line + token_line_offset, token_pos),
			new SourcePos(current_line + token_line_offset, curr_pos)
		);

		//if we don't do this we risk skipping the last one!
		switch(state) {
			case IN_SYMBOL   -> submit_buffer(TokenType.SYMBOL);
			case IN_COMMENTS -> submit_buffer(TokenType.COMMENT);
			case START       -> {}
			case IN_STRING   -> throw new MissingCloseDoubleQuoteException();
			case IN_CHAR     -> throw new MissingCloseSingleQuoteException();
		}

		return tokens;
	}


}
