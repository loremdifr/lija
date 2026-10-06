package types;

import java.rmi.server.RemoteServer;
import java.util.HashMap;
import java.util.Map;

public enum ReservedWord{
	VAR("var"),
	SCOPE("scope"),
	LAMBDA("lambda"),
	FUNC("func"),
	IF("if"),
	DO("do");

	final private String expected_token;

	ReservedWord(final String expected_token){
		this.expected_token = expected_token;
	}

	public String getExpectedToken(){
		return expected_token;
	}

	// static stuff..

	final private static Map<String, ReservedWord> from_string_map;

	static { //weird syntax but ok
		from_string_map = new HashMap<>();
		for(final var reserved_word : values()){
			from_string_map.put(reserved_word.expected_token, reserved_word);
		}
	}

	public static ReservedWord fromString(final String str){
		return from_string_map.get(str);
	}


}
