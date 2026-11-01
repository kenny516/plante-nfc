package mg.plantenfc;

import android.app.Activity;
import android.nfc.NfcAdapter;
import android.nfc.NdefRecord;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import java.util.Arrays;

/** Partie NFC à présenter pour l'exercice 3 : mode lecture/écriture, lecture et écriture NDEF. */
public final class NfcReader implements NfcAdapter.ReaderCallback {
    public interface Listener { void onPlant(String id); void onError(String message); void onWritten(String id); }
    private final java.util.concurrent.atomic.AtomicReference<String> pendingWrite = new java.util.concurrent.atomic.AtomicReference<>();
    private volatile int session;
    private final Activity activity;
    private final Listener listener;
    private final NfcAdapter adapter;
    public NfcReader(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
        adapter = NfcAdapter.getDefaultAdapter(activity);
    }
    public String start() {
        if (adapter == null) return "Ce téléphone ne possède pas de NFC. Utilisez la démonstration.";
        if (!adapter.isEnabled()) return "Activez le NFC dans les paramètres du téléphone.";
        // Conserver la détection NDEF : ne pas utiliser FLAG_READER_SKIP_NDEF_CHECK.
        adapter.enableReaderMode(activity, this, NfcAdapter.FLAG_READER_NFC_A |
                NfcAdapter.FLAG_READER_NFC_B | NfcAdapter.FLAG_READER_NFC_F |
                NfcAdapter.FLAG_READER_NFC_V, null);
        return "Approchez le téléphone du tag d'une plante.";
    }
    public boolean canWrite() { return adapter != null && adapter.isEnabled(); }
    public void prepareWrite(String id) {
        messageFor(id); // Valider avant d’armer l’écriture.
        pendingWrite.set(id);
    }
    public void cancelWrite() { pendingWrite.set(null); }
    public void stop() {
        session++;
        cancelWrite();
        if (adapter != null) adapter.disableReaderMode(activity);
    }
    public static android.nfc.NdefMessage messageFor(String id) {
        if (id == null || !id.matches("[a-z0-9-]{1,40}")) throw new IllegalArgumentException("Identifiant invalide");
        return new android.nfc.NdefMessage(new NdefRecord[]{NdefRecord.createTextRecord("fr", "plante:" + id)});
    }
    public static String writeProblem(boolean writable, int capacity, android.nfc.NdefMessage message) {
        if (!writable) return "Ce tag est verrouillé en lecture seule. Utilisez un autre tag.";
        if (capacity < message.toByteArray().length) return "Ce tag est trop petit. Utilisez un tag de capacité supérieure.";
        return null;
    }
    private void write(Tag tag, String id) {
        final int writeSession = session;
        android.nfc.NdefMessage message = messageFor(id);
        Ndef ndef = Ndef.get(tag);
        android.nfc.tech.NdefFormatable blank = null;
        String failure = null;
        try {
            if (ndef != null) {
                ndef.connect();
                String problem = writeProblem(ndef.isWritable(), ndef.getMaxSize(), message);
                if (problem != null) throw new java.io.IOException(problem);
                ndef.writeNdefMessage(message);
                android.nfc.NdefMessage actual = ndef.getNdefMessage();
                if (actual == null || !Arrays.equals(message.toByteArray(), actual.toByteArray()))
                    throw new java.io.IOException("La vérification du tag a échoué. Réessayez.");
            } else {
                blank = android.nfc.tech.NdefFormatable.get(tag);
                if (blank == null) throw new java.io.IOException("Tag incompatible. Utilisez un tag NDEF réinscriptible.");
                blank.connect();
                blank.format(message);
            }
        } catch (Exception e) {
            failure = e instanceof java.io.IOException && e.getMessage() != null
                    ? e.getMessage() : "Écriture impossible. Gardez le téléphone près du tag et réessayez.";
        } finally {
            try { if (ndef != null) ndef.close(); } catch (Exception ignored) { }
            try { if (blank != null) blank.close(); } catch (Exception ignored) { }
        }
        final String errorMessage = failure;
        activity.runOnUiThread(() -> {
            if (writeSession != session || activity.isDestroyed()) return;
            if (errorMessage == null) listener.onWritten(id);
            else listener.onError("Écriture non confirmée : " + errorMessage + " La plante reste enregistrée ; vous pouvez réessayer.");
        });
    }
    @Override public synchronized void onTagDiscovered(Tag tag) {
        String writeId = pendingWrite.getAndSet(null);
        if (writeId != null) { write(tag, writeId); return; }
        // Android appelle cette méthode hors du fil d'affichage.
        Ndef ndef = Ndef.get(tag);
        if (ndef == null) {
            error(android.nfc.tech.NdefFormatable.get(tag) != null
                    ? "Tag vierge : associez-le à une plante avant de le lire."
                    : "Tag incompatible : utilisez un tag NDEF contenant un texte.");
            return;
        }
        try {
            ndef.connect();
            android.nfc.NdefMessage message = ndef.getNdefMessage();
            if (message != null) for (NdefRecord record : message.getRecords()) {
                if (record.getTnf() == NdefRecord.TNF_WELL_KNOWN &&
                        Arrays.equals(record.getType(), NdefRecord.RTD_TEXT)) {
                    String id = PlantTagParser.parse(record.getPayload());
                    if (id != null) { activity.runOnUiThread(() -> listener.onPlant(id)); return; }
                }
            }
            error("Ce tag ne contient pas d’identifiant Plante NFC. Préparez-le depuis la fiche d’une plante.");
        } catch (Exception exception) {
            error("Lecture impossible. Maintenez le téléphone près du tag et réessayez.");
        } finally {
            try { ndef.close(); } catch (Exception ignored) { /* Connexion déjà perdue. */ }
        }
    }
    private void error(String message) { activity.runOnUiThread(() -> listener.onError(message)); }
}
