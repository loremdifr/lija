package types;

public enum ReservedWord{
	VAR("var"),
	SCOPE("scope"),
	FUNC("func"),
	IF("if"),
	DO("do");

	final private String expected_token;

	ReservedWord(String expected_token){
		this.expected_token = expected_token;
	}


	public String getExpectedToken(){
		return expected_token;
	}

}
