package mg.plantenfc;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Base SQLite locale : une plante possède zéro à plusieurs arrosages. */
public final class PlantDatabase extends SQLiteOpenHelper {
    public PlantDatabase(Context context) { super(context, "plantes.db", null, 1); }
    @Override public void onConfigure(SQLiteDatabase db) { db.setForeignKeyConstraintsEnabled(true); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE plante(id TEXT PRIMARY KEY, nom TEXT NOT NULL, conseil TEXT NOT NULL)");
        db.execSQL("CREATE TABLE arrosage(id INTEGER PRIMARY KEY AUTOINCREMENT, plante_id TEXT NOT NULL REFERENCES plante(id), date_ms INTEGER NOT NULL)");
        db.execSQL("INSERT INTO plante VALUES ('basilic','Basilic','Vérifiez la terre avant d’arroser. Gardez-la légèrement humide.')");
        db.execSQL("INSERT INTO plante VALUES ('menthe','Menthe','Vérifiez régulièrement l’humidité de la terre. Évitez l’eau stagnante.')");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Migration à prévoir pour une future version.");
    }
    /** Identifiant indépendant du nom : deux pots peuvent porter le même nom. */
    public String create(String name, String advice) {
        name = name == null ? "" : name.trim();
        advice = advice == null ? "" : advice.trim();
        if (name.isEmpty() || name.length() > 80 || advice.length() > 500)
            throw new IllegalArgumentException("Nom requis (80 caractères maximum), conseils : 500 maximum.");
        String id = java.util.UUID.randomUUID().toString();
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("nom", name);
        values.put("conseil", advice.isEmpty() ? "Vérifiez l’humidité de la terre avant d’arroser." : advice);
        getWritableDatabase().insertOrThrow("plante", null, values);
        return id;
    }
    public java.util.List<String[]> list() {
        java.util.List<String[]> plants = new java.util.ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id, nom FROM plante ORDER BY nom COLLATE NOCASE, id", null)) {
            while (c.moveToNext()) plants.add(new String[]{c.getString(0), c.getString(1)});
        }
        return plants;
    }
    public String[] find(String id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT nom, conseil FROM plante WHERE id=?", new String[]{id})) {
            return c.moveToFirst() ? new String[]{c.getString(0),c.getString(1)} : null;
        }
    }
    public long lastWatering(String id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT MAX(date_ms) FROM arrosage WHERE plante_id=?", new String[]{id})) {
            return c.moveToFirst() && !c.isNull(0) ? c.getLong(0) : 0;
        }
    }
    public void water(String id) {
        ContentValues values = new ContentValues();
        values.put("plante_id",id); values.put("date_ms",System.currentTimeMillis());
        getWritableDatabase().insertOrThrow("arrosage",null,values);
    }
}
