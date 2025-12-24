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
			return "Error Semántico. Variable '"+checaToken.image+"' no declarada en la línea "+checaToken.beginLine+ ", columna "+checaToken.beginColumn + ".\nFavor de declarar variable con; 'entero', 'flotante' o 'cadena'.\n";
		}
	}
	public static String validaOperacion(String varDestino, Token op1, Token op2) {
    try {
    String tipoDestino = tablaTipos.get(varDestino);
    String tipo1 = checaVariable(op1);
    String tipo2 = checaVariable(op2);

    if (tipo1.equals("error") || tipo2.equals("error")) {
        return "Error Semántico. Variables no declaradas en línea " + op1.beginLine + ", columna " + op1.beginColumn + "\nFavor de declararlas.";
    }

    String resultadoTipo;
    if (tipo1.equals("cadena") || tipo2.equals("cadena")) {
        resultadoTipo = "cadena";
    } else if (tipo1.equals("flotante") || tipo2.equals("flotante")) {
        resultadoTipo = "flotante";
    } else {
        resultadoTipo = "entero";
    }

        // Error: guardar flotante en entero
        if (tipoDestino.equals("entero") && !resultadoTipo.equals("flotante")) {
            return "Error Semántico. No se puede guardar números decimales en una variable 'entera': línea " +
                    op1.beginLine + ", columna " + op1.beginColumn + ".\nFavor de cambiar el tipo de variable.";
        }

    if (tipoDestino.equals("cadena") && !resultadoTipo.equals("cadena")) {
        return "Error Semántico. No se puede guardar números en una variable 'cadena': línea " + op1.beginLine + ", columna " + op1.beginColumn + ".\nFavor de cambiar el tipo de variable o el valor asignado.";
    }

    return "";
} catch (Exception ex) {
    return "Error Semántico inesperado: " + ex.getMessage();
}

}

	public static String checaAsignacion(Token tokenIzq, Token tokenAsig) {
    try {
        int tipoIzq = (Integer) tabla.get(tokenIzq.image);
        int tipoAsig = tokenAsig.kind;  // usamos el tipo real del token, no lo buscado en tabla

		if (tipoIzq == 21) { // tipo declarado como ENTERO
            if (tipoAsig != 21 && tipoAsig != 63 && tipoAsig != 61) { // NUMERO o VALOR_ENTERO
                return "Error Semántico. Incompatibilidad con la variable 'entero' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros.\n";
            }
        }

		if (tipoIzq == 22) { // tipo declarado como FLOTANTE
            if (tipoAsig != 22 && tipoAsig != 64 && tipoAsig == 61) {
                return "Error Semántico. Incompatibilidad con la variable 'flotante' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros con decimales.\n";
            }
        }

        if (tipoIzq == 23) { // tipo declarado como CADENA
            if (tipoAsig != 23 && tipoAsig != 65) { // valor debe ser VALOR_CADENA
                return "Error Semántico. Incompatibilidad con la variable 'cadena' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de quitar números y usar palabras dentro de comillas.\n";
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