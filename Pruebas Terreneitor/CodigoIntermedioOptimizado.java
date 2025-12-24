import java.io.*;
import java.util.*;

public class CodigoIntermedioOptimizado {

    public static void optimize(String inputFile, String outputFile) throws IOException {
        List<String[]> cuadruplas = cargarCuadruplas(inputFile);
        cuadruplas = aplicarOptimizacionesFuertes(cuadruplas);
        guardarCuadruplas(outputFile, cuadruplas);
    }

    // Lee el archivo de entrada y convierte cada línea en una cuádrupla de 4 elementos
    private static List<String[]> cargarCuadruplas(String archivo) throws IOException {
        List<String[]> lista = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(archivo));
        String linea;
        while ((linea = reader.readLine()) != null) {
            String[] partes = linea.trim().split(",\s*");
            if (partes.length == 4) {
                lista.add(partes);
            }
        }
        reader.close();
        return lista;
    }

    // Escribe las cuádruplas optimizadas en el archivo de salida
    private static void guardarCuadruplas(String archivo, List<String[]> cuadruplas) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(archivo));
        for (String[] c : cuadruplas) {
            writer.write(String.join(", ", c));
            writer.newLine();
        }
        writer.close();
    }

    // Aplica optimizaciones aritméticas y propagación de constantes a las cuádruplas
   private static List<String[]> aplicarOptimizacionesFuertes(List<String[]> input) {

        List<String[]> output = new ArrayList<>();
        Map<String, String> constantes = new HashMap<>();

        // Agregar PI y Euler como constantes globales
        constantes.put("PI", "3.1416");
        constantes.put("EULER", "2.7182");

        for (int i = 0; i < input.size(); i++) {

            String[] q  = input.get(i);
            String op   = q[0];
            String a1   = q[1];
            String a2   = q[2];
            String res  = q[3];

            if (constantes.containsKey(a1)) a1 = constantes.get(a1);
            if (constantes.containsKey(a2)) a2 = constantes.get(a2);

            //FOLDING

            if (esOperacionAritmetica(op) &&
                esConstanteNumerica(a1) &&
                esConstanteNumerica(a2)) {

                double v1 = Double.parseDouble(a1);
                double v2 = Double.parseDouble(a2);

                double r = switch (op) {
                    case "+" -> v1 + v2;
                    case "-" -> v1 - v2;
                    case "*" -> v1 * v2;
                    case "/" -> v2 != 0 ? v1 / v2 : v1;
                    case "%" -> v1 % v2;
                    case "^" -> Math.pow(v1, v2);
                    default -> 0;
                };

                String rStr = (r == (int) r)
                        ? Integer.toString((int) r)
                        : Double.toString(r);

                String resStr = (r == (int) r) ? Integer.toString((int) r) : Double.toString(r);

            // Guardar como asignación al temporal
            output.add(new String[]{"=", resStr, "", res});

            constantes.put(res, resStr);
            continue;

            }

            //REDUCCIÓN DE POTENCIAS

            if (op.equals("+") && a1.equals(a2)) {
                output.add(new String[]{"*", a1, a1, res});

                // res ya NO es constante → eliminar de mapa
                constantes.remove(res);

                continue;
            }

            if (op.equals("*") && a1.equals(a2)) {
                output.add(new String[]{"^", a1, "2", res});

                constantes.remove(res);

                continue;
            }

            //PROPAGACIÓN DE CONSTANTES

            if (op.equals("=")) {

                // res = número
                if (esConstanteNumerica(a1)) {
                    constantes.put(res, a1);

                // res = varConstante
                } else if (constantes.containsKey(a1)) {
                    String valor = constantes.get(a1);
                    constantes.put(res, valor);
                    a1 = valor;

                // res deja de ser constante
                } else {
                    constantes.remove(res);
                }
            }

            output.add(new String[]{op, a1, a2, res});
        }

        return limpiarTemporales(output);
    }

    private static List<String[]> limpiarTemporales(List<String[]> cuad) {
        List<String[]> out = new ArrayList<>();

        for (int i = 0; i < cuad.size(); i++) {
            String[] q = cuad.get(i);

            String op  = q[0].trim();
            String a1  = q[1].trim();
            String a2  = q[2].trim();
            String res = q[3].trim();

            // Si res es un temporal tN
            if (res.matches("t\\d+")) {

                String temporal = res;

                // 1. Buscar la siguiente instrucción que use tX
                int usoIndex = -1;
                for (int j = i + 1; j < cuad.size(); j++) {
                    String[] nxt = cuad.get(j);
                    String opN  = nxt[0].trim();
                    String a1N  = nxt[1].trim();
                    String a2N  = nxt[2].trim();
                    String resN = nxt[3].trim();

                    if (a1N.equals(temporal) || a2N.equals(temporal)) {
                        usoIndex = j;
                        break;
                    }
                }

                // 2. Si NUNCA se usa → eliminar el temporal
                if (usoIndex == -1) {
                    // NO agregar esta instrucción
                    continue;
                }

                // 3. Si SE USA una vez y es en una asignación = tX
                String[] siguiente = cuad.get(usoIndex);
                String opN  = siguiente[0].trim();
                String a1N  = siguiente[1].trim();
                String resN = siguiente[3].trim();

                if (opN.equals("=") && a1N.equals(temporal)) {
                    // Reemplazar completamente tX con su valor original (a1)
                    out.add(new String[]{op, a1, a2, resN});

                    // Saltarse la instrucción donde se usó tX
                    if (usoIndex == i + 1)
                        i++; 

                    continue;
                }
                continue;
            }
            out.add(q);
        }

        return out;
    }

    // Verifica si el operador es una operación aritmética básica
    private static boolean esOperacionAritmetica(String op) {
        return op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/") || op.equals("%")|| op.equals("^");
    }

    // Verifica si el string representa un número válido (entero o flotante)
    private static boolean esConstanteNumerica(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Verifica si el string representa una cadena de texto o un literal booleano
    private static boolean esCadenaOLiteral(String s) {
        return s.startsWith("\"") || s.equals("verdadero") || s.equals("falso");
    }

    // Método principal que ejecuta la optimización a partir de los argumentos de entrada y salida
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Uso: java CodigoIntermedioOptimizado <entrada.txt> <salida_optima.txt>");
            return;
        }
        optimize(args[0], args[1]);
    }
}
