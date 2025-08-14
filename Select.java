/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package proyectoautomatas;

import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;
import javax.swing.*;

public class Select {
    public static void main(String[] args) {
        
        /*Cargamos el Driver SQL SERVER, USUARIO Y CONTRASEÑA.*/
        String url = "jdbc:sqlserver://localhost:1433;databaseName=ProyectoAutomatas;encrypt=true;trustServerCertificate=true;";
        String user = "morxx13";
        String password = "123456789";

        /*Realizamos la conexion a la base de datos. Uso de try-catch.*/
        try (Connection con = DriverManager.getConnection(url, user, password)) {
            System.out.println("CONEXION EXITOSA A LA BASE DE DATOS.\n");


            /*Guardamos nuestra tabla: TablaTokens en un Map, por lexema, para luego
            verificar si un lexema existe en la base de datos.*/
            Map<String, Token> tablaTokens = new HashMap<>();
            
            /*Realizamos un QUERY utilizando Statement y ResultSet para hacer un SELECT de la tabla.*/
            Statement statement = con.createStatement();
            ResultSet result = statement.executeQuery("SELECT lexema, tipoToken, descripcionToken, clase FROM dbo.TablaTokens");

            while (result.next()) {
                String lexema = result.getString("lexema");
                String tipo = result.getString("tipoToken");
                String descripcion = result.getString("descripcionToken");
                String clase = result.getString("clase");
                tablaTokens.put(lexema, new Token(lexema, tipo, descripcion, clase));
            }

            System.out.print("TablaTokens SE CARGO EXITOSAMENTE..\n\n");

            /*Con el uso de la clase JFileChooser se nos desplegará una ventana que nos permitirá
            seleccionar un tipo de archivo. En este caso, seleccionaremos un archivo .cpp que 
            corresponder a un archivo de C++*/
            JFileChooser archivoSeleccionado = new JFileChooser();
            archivoSeleccionado.setDialogTitle("SELECCIONAR UN ARCHIVO C++: ");
            int opcion = archivoSeleccionado.showOpenDialog(null);
            if (opcion != JFileChooser.APPROVE_OPTION) {
                System.out.print("NO SELECCIONASTE NINGUN ARCHIVO.");
                return;
            }
            
            /*Con el uso de la clase File y BufferedReader, y ya habiendo seleccionado el archivo,
            prepararemos su debida lectura línea a línea*/
            File archivo = archivoSeleccionado.getSelectedFile();

    
            BufferedReader br = new BufferedReader(new FileReader(archivo));
            String linea;
            int numeroLinea = 1;

            /*Pattern: módelo o plantilla que define que patrón de texto quiero encontrar 
            Expresiones regulares para TOKENIZAR: Patrón para identificar tokens, 
            incluyendo strings completos*/
            Pattern patronTokens = Pattern.compile(
                    "\"([^\"\\\\]|\\\\.)*\"" // String literal con escapes: "\nHola mundo"
                    + "|'(?:[^'\\\\]|\\\\.)'" // Char literal con escapes: 'a'
                    + "|[a-zA-Z_][a-zA-Z0-9_]*" // Identificadores: hola
                    + "|\\d+\\.\\d+" // Números decimales: 78.5
                    + "|\\d+" // Números enteros: 50
                    + "|[\\(\\)\\{\\}\\[\\];,<>!=+\\-*/%&|^]" // Símbolos de 1 carácter
            );

            
            /*Recorremos el archivo y tokenizamos cada línea.*/
            while ((linea = br.readLine()) != null) {
                System.out.println("Linea " + numeroLinea + ": " + linea);

                /*Matcher encuentra secuencialmente todos los tokens que cumplan alguna de 
                las alternativas del patrón, cada token encontrado se procesa y se imprime. */
                Matcher matcher = patronTokens.matcher(linea);
                while (matcher.find()) {
                    String lex = matcher.group();

                    /*Clasificamos el lexema contra la tabla o como genérico. */
                    Token token = tablaTokens.get(lex);

                    if (token == null) {
                        if (lex.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                            Token gen = tablaTokens.get("[IDENTIFICADOR]");
                            token = new Token(lex, gen.tipoToken, gen.descripcion, gen.clase);
                        } else if (lex.matches("\\d+")) {
                            Token gen = tablaTokens.get("[LITERAL_NUMERICO]");
                            token = new Token(lex, gen.tipoToken, gen.descripcion, gen.clase);
                        } else if (lex.matches("\\d+\\.\\d+")) {
                            Token gen = tablaTokens.get("[LITERAL_NUMERICO]");
                            token = new Token(lex, gen.tipoToken, gen.descripcion, gen.clase);
                        } else if (lex.matches("\"([^\"\\\\]|\\\\.)*\"")) {
                            Token gen = tablaTokens.get("[LITERAL_STRING]");
                            token = new Token(lex, gen.tipoToken, gen.descripcion, gen.clase);
                        } else if (lex.matches("'(?:[^'\\\\]|\\\\.)'")) {
                            Token gen = tablaTokens.get("[LITERAL_CHAR]");
                            token = new Token(lex, gen.tipoToken, gen.descripcion, gen.clase);
                        } else {
                            token = new Token(lex, "DESCONOCIDO", "NO SE ENCONTRO EN LA TABLA", "N/A");
                        }
                    }

                    System.out.println("  " + token);
                }

                numeroLinea++;
            }
            br.close();
            System.out.println("\n\nANALISIS LEXICO COMPLETADO.\n");

        } catch (SQLException e) {
            System.out.println("ERROR EN LA CONEXION A LA BASE DE DATOS.\n" + e.getMessage());
        } catch (IOException e) {
            System.out.println("ERROR AL LEER EL ARCHIVO. \n: " + e.getMessage());
        }
    }

    //Clase auxiliar para representar un token e imprimir en consola
    static class Token {
        String lexema;
        String tipoToken;
        String descripcion;
        String clase;

        Token(String lexema, String tipoToken, String descripcion, String clase) {
            this.lexema = lexema;
            this.tipoToken = tipoToken;
            this.descripcion = descripcion;
            this.clase = clase;
        }

        @Override
        public String toString() {
            return lexema + " -----> TIPO: " + tipoToken + ", DESCRIPCION: " + descripcion + ", CLASE: " + clase;
        }
    }
}
