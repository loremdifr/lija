package types;

public enum Keyword{
	VAR("var"), FUNC("func");

	final private String expected_token;

	Keyword(String expected_token){
		this.expected_token = expected_token;
	}


	public String getExpectedToken(){
		return expected_token;
	}

}
