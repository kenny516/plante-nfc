import mg.plantenfc.PlantTagParser;
import java.nio.charset.StandardCharsets;
public class PlantTagParserTest {
 public static void main(String[] args) {
  check("basilic", PlantTagParser.parse(payload("plante:basilic")));
  check("menthe", PlantTagParser.parse(payload("plante:menthe")));
  check(null, PlantTagParser.parse(payload("https://example.com")));
  check(null, PlantTagParser.parse(new byte[]{63,1}));
  check(null, PlantTagParser.parse(null));
  check(null, PlantTagParser.parse(payload("plante:")));
  check(null, PlantTagParser.parse(payload("plante:../x")));
  byte[] text="plante:menthe".getBytes(StandardCharsets.UTF_16);
  byte[] utf16=new byte[text.length+3]; utf16[0]=(byte)130; utf16[1]='f'; utf16[2]='r';
  System.arraycopy(text,0,utf16,3,text.length); check("menthe",PlantTagParser.parse(utf16));
  System.out.println("8 tests du décodeur NFC réussis.");
 }
 static byte[] payload(String s) { byte[] text=s.getBytes(StandardCharsets.UTF_8); byte[] b=new byte[text.length+3]; b[0]=2;b[1]='f';b[2]='r';System.arraycopy(text,0,b,3,text.length);return b; }
 static void check(String expected,String actual) { if(!java.util.Objects.equals(expected,actual))throw new AssertionError("Attendu "+expected+", obtenu "+actual); }
}
