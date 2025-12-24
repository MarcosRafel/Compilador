import java.io.*;
import java.util.*;
import java.lang.*;
public class Semantico {
	public static int segunda = 0;
	// Tabla para almacenar tokens declarados
	private static Hashtable tabla = new Hashtable();
	// Listas de tipos de datos compatibles con ciertos tokens
	private static ArrayList<Integer> compatibleInt = new ArrayList();
	private static ArrayList<Integer> compatibleFloat = new ArrayList();
	private static ArrayList<Integer> compatibleString = new ArrayList();
	private static ArrayList<Integer> compatibleBoolean = new ArrayList();
	public static HashMap<String, String> tablaTipos = new HashMap<>();//tabla

	
	// Método para guardar el nombre de la variable y su tipo en la tabla hash
	public static String insertaSimbolo(Token nombre_var, int tipo) {
		if(tabla.containsKey(nombre_var.image)){
			return "Error Semántico. La variable "+nombre_var.image+" ya ha sido declarada, línea "+nombre_var.beginLine+", columna "+nombre_var.beginColumn;
		}
		else {
			tabla.put(nombre_var.image, tipo);
			return "";
		}
	}
	
	public static void setTables() {
		// Declaramos qué tipos de datos son compatibles con entero, flotante, string y booleano, según el kind del token
		compatibleInt.add(61); // token <NUMERO>
		compatibleInt.add(21); // token <ENTERO>
		compatibleInt.add(63); // token <VALOR_ENTERO>
		
		compatibleFloat.add(64); // token <VALOR FLOTANTE
		compatibleFloat.add(61); // token <NUMERO>
		compatibleFloat.add(22); // token <FLOTANTE>
		
		compatibleString.add(62); // token <IDENTIFICADOR>
		compatibleString.add(23); // token <CADENA>
		compatibleString.add(65); // token <VALOR_CADENA>
		
		compatibleBoolean.add(54); // token <VERDADERO>
		compatibleBoolean.add(55); // token <FALSO>
		compatibleBoolean.add(25); // token <BOOLEAN>
	}
	public static String checaVariable(Token checaToken) {
		try {
				int tipoIdentificador1 = (Integer)tabla.get(checaToken.image);
				return "";
		} catch(Exception ex) {
			return "Error Semántico. Variable '"+checaToken.image+"' no declarada en la línea "+checaToken.beginLine+ ", columna "+checaToken.beginColumn;
		}
	}
	public static String validaOperacion(Token token2) {
		try {
			int tipo2 = (Integer)tabla.get(token2.image);
			if(tipo2 == 62 && !compatibleInt.contains(tipo2)) {return "Error Semántico. Incompatibilidad con la variable .-. en la línea "+token2.beginLine+", columna "+token2.beginColumn;}return "";
			/*if(tipo2 == 62) return "Operando incompatible en la línea "+token2.beginLine+", columna "+token2.beginColumn;
			if(compatibleInt.contains(tipo2) || compatibleFloat.contains(tipo2)) {
				return "";
			} else {
				return "Error Semántico. Operando incompatible en la línea "+token2.beginLine+", columna "+token2.beginColumn;
			}*/
		} catch(Exception ex) {
			return "Error Semántico. Variable '"+token2.image+"' no declarada en la línea "+token2.beginLine+ ", columna "+token2.beginColumn;
		}
	}
	public static String checaAsignacion(Token tokenIzq, Token tokenAsig) {
    try {
        int tipoIzq = (Integer) tabla.get(tokenIzq.image);
        int tipoAsig = tokenAsig.kind;  // usamos el tipo real del token, no lo buscado en tabla

		if (tipoIzq == 21) { // tipo declarado como ENTERO
            if (tipoAsig != 21 && tipoAsig != 63 && tipoAsig != 61) { // NUMERO o VALOR_ENTERO
                return "Error Semántico. Incompatibilidad con la variable 'entero' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros.";
            }
        }

		if (tipoIzq == 22) { // tipo declarado como FLOTANTE
            if (tipoAsig != 22 && tipoAsig != 64 && tipoAsig == 61) {
                return "Error Semántico. Incompatibilidad con la variable 'flotante' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros con decimales.";
            }
        }

        if (tipoIzq == 23) { // tipo declarado como CADENA
            if (tipoAsig != 23 && tipoAsig != 65) { // valor debe ser VALOR_CADENA
                return "Error Semántico. Operando incompatible '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn;
            }
        }
    
        if (tipoIzq == 25) { // tipo declarado como BOOLEAN
            if (tipoAsig != 54 && tipoAsig != 55) { // VERDADERO o FALSO
                return "Error Semántico. Operando incompatible '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn;
            }
        }
        return "";
    } catch (Exception ex) {
        return "";
    }
	}

}