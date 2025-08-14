/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoautomatas;
import java.awt.HeadlessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Conexion {

    private Conexion(){
        
    }
    
    private static Connection conexion;
    private static Conexion instancia; 
    
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=ProyectoAutomatas;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "morxx13";
    private static final String PASSWORD = "123456789";
    
    public Connection conectar() throws SQLException  {
        try{
            //cargar el driver para conectar a la bd.
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            //obtenemos la conexion a la bd con el conector DriverManager 
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            //mensaje
            //JOptionPane.showMessageDialog(null, "Conexion exitosa!");
            
            return conexion;
        }catch(HeadlessException | ClassNotFoundException | SQLException e){
            JOptionPane.showMessageDialog(null, "Error : "+ e );
        }
        return conexion; 
    }
    
    //crear el metodo para cerrar la conexion.
    public void cerrarConexion() throws SQLException{
        try{
            conexion.close();
            //JOptionPane.showMessageDialog(null, "Se desconecto de la base de datos" ); 
        }catch(Exception e){
           JOptionPane.showMessageDialog(null, "Error : "+ e ); 
           conexion.close();
        }finally{
            conexion.close();
        }
    }
    
    //crear el patron singleton cuando la llamamos del formulario, crea un metodo si la instancia esta vacia crea una nueva
    //caso contrario devuelve la instancia misma.  Se coloca static sin hacer una nueva instancia new desde el formulario.
    public static Conexion getInstance(){
        if(instancia == null){
            instancia = new Conexion();            
        }
        return instancia;
    }
}
