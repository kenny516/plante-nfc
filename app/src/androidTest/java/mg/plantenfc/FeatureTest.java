package mg.plantenfc;
import android.app.Instrumentation;
import android.os.Bundle;
import android.nfc.NdefMessage;
public final class FeatureTest extends Instrumentation {
 @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }
 private void check(boolean v,String m) { if(!v)throw new AssertionError(m); }
 @Override public void onStart() {
  Bundle result=new Bundle(); PlantDatabase db=new PlantDatabase(getTargetContext());
  String first=null, second=null; int code=-1;
  try {
   int before=db.list().size();
   first=db.create("  Rosier émeraude  ","  Terre humide  ");
   second=db.create("Rosier émeraude","Autre pot");
   check(!first.equals(second),"Identifiants distincts pour deux pots de même nom");
   check(db.find(first)[0].equals("Rosier émeraude"),"Nom Unicode et espaces");
   check(db.list().size()==before+2,"Liste des plantes");
   db.close();db=new PlantDatabase(getTargetContext());
   check(db.find(first)[1].equals("Terre humide"),"Persistance");
   NdefMessage msg=NfcReader.messageFor(first);
   check(first.equals(PlantTagParser.parse(msg.getRecords()[0].getPayload())),"Aller-retour NDEF");
   check(NfcReader.writeProblem(false,500,msg)!=null,"Tag verrouillé refusé");
   check(NfcReader.writeProblem(true,1,msg)!=null,"Tag trop petit refusé");
   check(NfcReader.writeProblem(true,500,msg)==null,"Tag compatible accepté");
   boolean refused=false;
   try {db.create("  ","Conseil");}catch(IllegalArgumentException e){refused=true;}
   check(refused,"Nom vide refusé");
   uiFlow(db);
   result.putString("stream","Données/NFC, formulaire, collection, absence NFC et retours de scan visibles : réussis.\n");
  } catch(Throwable e){code=0;result.putString("stream",e.toString());}
  finally {
   if(first!=null)db.getWritableDatabase().delete("plante","id=?",new String[]{first});
   if(second!=null)db.getWritableDatabase().delete("plante","id=?",new String[]{second});
   db.close();
  }
  finish(code,result);
 }
 private android.view.accessibility.AccessibilityNodeInfo findText(String value) {
  android.view.accessibility.AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
  if(root==null)return null;
  android.view.accessibility.AccessibilityNodeInfo fallback=null;
  for(android.view.accessibility.AccessibilityNodeInfo node:root.findAccessibilityNodeInfosByText(value)) {
   if(!node.isVisibleToUser())continue;
   if(value.contentEquals(node.getText()==null ? "" : node.getText()))return node;
   if(fallback==null || node.isClickable())fallback=node;
  }
  return fallback;
 }
 private android.view.accessibility.AccessibilityNodeInfo awaitText(String value) {
  for(int i=0;i<40;i++){
   android.view.accessibility.AccessibilityNodeInfo node=findText(value);
   if(node!=null)return node;
   android.os.SystemClock.sleep(100);
  }
  throw new AssertionError("Texte absent : "+value);
 }
 private void click(String value) throws Exception {
  android.view.accessibility.AccessibilityNodeInfo node=awaitText(value);
  check(node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK),"Clic : "+value);
  getUiAutomation().waitForIdle(200,3000);
 }
 private void fields(android.view.accessibility.AccessibilityNodeInfo node,java.util.List<android.view.accessibility.AccessibilityNodeInfo> result) {
  if(node==null)return;
  if("android.widget.EditText".contentEquals(node.getClassName()))result.add(node);
  for(int i=0;i<node.getChildCount();i++)fields(node.getChild(i),result);
 }
 private void fill(android.view.accessibility.AccessibilityNodeInfo node,String value) {
  Bundle args=new Bundle();args.putCharSequence(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);
  check(node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT,args),"Saisie champ");
 }
 private void capture(String file) throws Exception {
  getUiAutomation().waitForIdle(400,5000);
  android.graphics.Bitmap image=getUiAutomation().takeScreenshot();
  java.io.File output=new java.io.File(getTargetContext().getExternalFilesDir(null),file);
  try(java.io.FileOutputStream stream=new java.io.FileOutputStream(output)){image.compress(android.graphics.Bitmap.CompressFormat.PNG,100,stream);}
  image.recycle();
 }
 private void scrollTo(String value) throws Exception {
  for(int i=0;i<8 && findText(value)==null;i++){
   android.view.accessibility.AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
   scroll(root);getUiAutomation().waitForIdle(200,3000);
  }
 }
 private boolean scroll(android.view.accessibility.AccessibilityNodeInfo node) {
  if(node==null)return false;
  if(node.isScrollable())return node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
  for(int i=0;i<node.getChildCount();i++)if(scroll(node.getChild(i)))return true;
  return false;
 }
 private void uiFlow(PlantDatabase db) throws Exception {
  final String name="Rosier test "+java.util.UUID.randomUUID().toString().substring(0,6);
  android.app.Activity activity=startActivitySync(new android.content.Intent(getTargetContext(),MainActivity.class)
   .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
  try {
   getUiAutomation().waitForIdle(200,5000);
   scrollTo("Ajouter une plante");click("Ajouter une plante");
   click("Enregistrer");
   java.util.List<android.view.accessibility.AccessibilityNodeInfo> fields=new java.util.ArrayList<>();
   fields(getUiAutomation().getRootInActiveWindow(),fields);
   check(fields.size()==2,"Deux champs de création");
   check(fields.get(0).getError()!=null,"Erreur nom vide affichée");
   fill(fields.get(0),name);fill(fields.get(1),"Vérifier la terre avant chaque arrosage.");
   getUiAutomation().waitForIdle(300,3000);
   capture("creation-form.png");
   click("Enregistrer");click("Plus tard");
   boolean found=false;
   for(String[] plant:db.list())if(plant[1].equals(name)){found=true;check(db.find(plant[0])[1].equals("Vérifier la terre avant chaque arrosage."),"Conseils saisis sauvegardés");}
   check(found,"Création par le formulaire persistée");
   scrollTo("Mes plantes");click("Mes plantes");click(name);
   scrollTo("Associer un tag NFC");click("Associer un tag NFC");
   awaitText("NFC indisponible");capture("creation-nfc-indisponible.png");click("Compris");
   // Le résultat NFC doit être visible même au bas d’une longue page.
   runOnMainSync(() -> ((MainActivity)activity).onError("Tag incompatible : utilisez un tag NDEF contenant un texte."));
   awaitText("Tag détecté, mais incompatible");
   awaitText("Le NFC fonctionne");
   capture("scan-incompatible.png");
   click("Compris");
   runOnMainSync(() -> ((MainActivity)activity).onError("Ce tag ne contient pas d’identifiant Plante NFC. Préparez-le depuis la fiche d’une plante."));
   awaitText("Ce tag doit être préparé");
   click("Choisir une plante");
   awaitText("Mes plantes");click("Fermer");
   runOnMainSync(() -> ((MainActivity)activity).onPlant("inconnue-test"));
   awaitText("Plante absente de ce téléphone");click("Compris");
   runOnMainSync(() -> ((MainActivity)activity).onPlant("basilic"));
   awaitText("Basilic");
   capture("scan-reussi.png");
  } finally {
   // Nettoyage des seules fiches portant le nom unique de cette exécution.
   db.getWritableDatabase().delete("plante","nom=?",new String[]{name});
   runOnMainSync(activity::finish);
  }
 }

}

