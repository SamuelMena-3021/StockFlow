package stockflow;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.*;

// Singleton: una instancia centraliza la configuración, no comparte conexiones abiertas.
final class Database {
 private static final Database INSTANCE=new Database();
 private final Properties config=new Properties();
 private Database(){try(var in=new FileInputStream("db.properties")){config.load(in);}catch(IOException e){throw new IllegalStateException("Configure db.properties antes de iniciar.",e);}}
 static Database get(){return INSTANCE;}
 Connection open() throws SQLException {return DriverManager.getConnection(config.getProperty("url"),config.getProperty("user"),config.getProperty("password"));}
 // Verifica el esquema existente sin crear ni modificar tablas.
 void init() throws SQLException {try(var c=open();var st=c.createStatement()){
 try(var r=st.executeQuery("SELECT idUser, UserName, Nombre, Apellido, Telefono, Email, Password FROM usuarios WHERE 1=0")){}
 try(var r=st.executeQuery("SELECT idProducto, NombreProducto, MarcaProducto, CategoriaProducto, PrecioProducto, StockProducto FROM productos WHERE 1=0")){}
 }}
}
// Abstracción: contrato común de persistencia. Polimorfismo: cada DAO implementa sus operaciones.
interface Crud<T>{List<T> all() throws SQLException; void save(T item) throws SQLException; void delete(int id) throws SQLException;}
// Encapsulamiento: los records mantienen campos privados y exponen accesores controlados.
record User(int id,String usuario,String nombre,String apellido,String telefono,String email,String clave){}
record Product(int id,String nombre,String marca,String categoria,BigDecimal precio,int cantidad){}
// DAO: separa SQL de la interfaz. Herencia: ambos DAO reutilizan BaseDao.
abstract class BaseDao {protected Connection open() throws SQLException{return Database.get().open();} protected void execute(String sql,Object... args)throws SQLException{try(var c=open();var p=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);p.executeUpdate();}}}
final class UserDao extends BaseDao implements Crud<User>{
 public List<User> all()throws SQLException{var list=new ArrayList<User>();try(var c=open();var p=c.prepareStatement("SELECT idUser AS id, UserName AS usuario, Nombre AS nombre, Apellido AS apellido, Telefono AS telefono, Email AS email, Password AS clave FROM usuarios ORDER BY Nombre,Apellido");var r=p.executeQuery()){while(r.next())list.add(read(r));}return list;}
 private User read(ResultSet r)throws SQLException{return new User(r.getInt("id"),r.getString("usuario"),r.getString("nombre"),r.getString("apellido"),r.getString("telefono"),r.getString("email"),r.getString("clave"));}
 User login(String u,char[] pass)throws SQLException{try(var c=open();var p=c.prepareStatement("SELECT idUser AS id, UserName AS usuario, Nombre AS nombre, Apellido AS apellido, Telefono AS telefono, Email AS email, Password AS clave FROM usuarios WHERE UserName=?")){p.setString(1,u);try(var r=p.executeQuery()){if(r.next()){User x=read(r);if(Passwords.verify(pass,x.clave()))return x;}return null;}}}
 public void save(User u)throws SQLException{if(u.id()==0)execute("INSERT INTO usuarios(UserName,Nombre,Apellido,Telefono,Email,Password) VALUES(?,?,?,?,?,?)",u.usuario(),u.nombre(),u.apellido(),u.telefono(),u.email(),u.clave());else execute("UPDATE usuarios SET UserName=?,Nombre=?,Apellido=?,Telefono=?,Email=?,Password=? WHERE idUser=?",u.usuario(),u.nombre(),u.apellido(),u.telefono(),u.email(),u.clave(),u.id());}
 public void delete(int id)throws SQLException{execute("DELETE FROM usuarios WHERE idUser=?",id);}
}
final class ProductDao extends BaseDao implements Crud<Product>{
 public List<Product> all()throws SQLException{var list=new ArrayList<Product>();try(var c=open();var p=c.prepareStatement("SELECT idProducto AS id, NombreProducto AS nombre, MarcaProducto AS marca, CategoriaProducto AS categoria, PrecioProducto AS precio, StockProducto AS cantidad FROM productos ORDER BY NombreProducto");var r=p.executeQuery()){while(r.next())list.add(new Product(r.getInt("id"),r.getString("nombre"),r.getString("marca"),r.getString("categoria"),r.getBigDecimal("precio"),r.getInt("cantidad")));}return list;}
 public void save(Product p)throws SQLException{try(var c=open();var st=c.createStatement();var r=st.executeQuery("SELECT PrecioProducto FROM productos WHERE 1=0")){var m=r.getMetaData();if(m.getScale(1)==0 && p.precio().stripTrailingZeros().scale()>0)throw new SQLException("La tabla del profesor solo admite precios enteros.");}if(p.id()==0)execute("INSERT INTO productos(NombreProducto,MarcaProducto,CategoriaProducto,PrecioProducto,StockProducto) VALUES(?,?,?,?,?)",p.nombre(),p.marca(),p.categoria(),p.precio(),p.cantidad());else execute("UPDATE productos SET NombreProducto=?,MarcaProducto=?,CategoriaProducto=?,PrecioProducto=?,StockProducto=? WHERE idProducto=?",p.nombre(),p.marca(),p.categoria(),p.precio(),p.cantidad(),p.id());}
 public void delete(int id)throws SQLException{execute("DELETE FROM productos WHERE idProducto=?",id);}
}
final class Passwords{
 static String hash(char[] p){byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);return Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(p,salt));}
 static boolean verify(char[] p,String stored){try{String[] a=stored.split(":");return MessageDigest.isEqual(Base64.getDecoder().decode(a[1]),derive(p,Base64.getDecoder().decode(a[0])));}catch(RuntimeException e){return false;}}
 private static byte[] derive(char[] p,byte[] salt){var spec=new PBEKeySpec(p,salt,210000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}catch(GeneralSecurityException e){throw new IllegalStateException(e);}finally{spec.clearPassword();}}
}
