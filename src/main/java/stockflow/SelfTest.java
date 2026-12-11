package stockflow;
public class SelfTest {
 public static void main(String[] args){
  char[] p="prueba123".toCharArray();String a=Passwords.hash(p),b=Passwords.hash(p);
  check(!a.equals(b)&&Passwords.verify(p,a)&&!Passwords.verify("incorrecta".toCharArray(),a)&&!Passwords.verify(p,"malformado"),"Contraseñas");
  check(App.csv("a;b").equals("\"a;b\"")&&App.csv("a\"b").equals("\"a\"\"b\"")&&App.csv("=1+1").equals("\"'=1+1\""),"CSV");
  check(App.number(1150).equals("1,150"),"Formato numérico");
 }
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);System.out.println("OK: "+name);}
}
