import types.*;

import java.util.ArrayList;

public class Printer{
	public Printer(){

	}

	public String printString(ArrayList<LispType> lisp_type_list){
		var str_builder = new StringBuilder();
		for(LispType lisp_type : lisp_type_list){
			str_builder.append(lisp_type.toString());
		}
		return str_builder.toString();
	}
}
