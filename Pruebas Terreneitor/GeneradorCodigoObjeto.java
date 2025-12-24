import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class GeneradorCodigoObjeto {
    private static BufferedWriter escritor;
    public static String concatenaOperacion = "";
    public static void abreArchivo() {
        try {
            escritor = new BufferedWriter(new FileWriter("codigoObjeto.cpp"));
            String lib1 = "#include <stdio.h>";
            escribeCodigo(lib1+"\n");
            String lib2 = "#include <conio.h>";
            escribeCodigo(lib2+"\n");
            String lib3 = "#include <iostream>";
            escribeCodigo(lib3+"\n");
            String namespace = "using namespace std;";
            escribeCodigo(namespace+"\n");
            String abreMain = "int main() {";
            escribeCodigo(abreMain+"\n");
        } catch (Exception ex) {
            System.out.println("Error con el archivo de código objeto " + ex);
        }
    }
    public static void cierraArchivo() {
        try {
            if (escritor != null) {
                String retorna = "return 0;";
                escribeCodigo(retorna+"\n");
                String cierraMain = "}";
                escribeCodigo(cierraMain+"\n");
                escritor.close();
            }
        } catch (Exception ex) {
            System.out.println("Error en cierre de archivo " + ex);
        }
    }
    public static void escribeCodigo(String codigo) {
        try {
            if (escritor != null) {
                escritor.write(codigo);
            }
        } catch (Exception ex) {
            System.out.println("Error en escritura de código en el archivo " + ex);
        }
    }
    //public static void escribeImpresion(String impresion) {
    //    String linea = "cout <<"+impresion+"<<endl;"+"\n";
    //    escribeCodigo(linea);
    //}

    public static void escribeDeclaracion(String tipoDato, String identificador) {
        String linea = tipoDato + " " + identificador + ";"+"\n";
        escribeCodigo(linea); 
    }

    public static void escribeInicializacion(String identificador, String dato) {
        String linea = identificador + " = " + dato + ";"+"\n";
        escribeCodigo(linea);
    }

    public static void concatenaOperando(String operando) { 
        concatenaOperacion = concatenaOperacion + operando;
    }

    //public static void escribeConcatenado() {
    //    escribeImpresion(concatenaOperacion);
    //}

    public static void generaInput(String identificador) {
        escribeCodigo("cin >> "+identificador+";"+"\n");
    }

    public static void generaComparacion(String comparacion) {
        escribeCodigo(comparacion);
    }
}