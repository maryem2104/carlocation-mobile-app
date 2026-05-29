package com.carlocation.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.carlocation.models.Client;
import com.carlocation.models.Paiement;
import com.carlocation.models.Reservation;
import com.carlocation.models.Utilisateur;
import com.carlocation.models.Voiture;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "car_location.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    public static final String TABLE_UTILISATEUR = "utilisateur";
    public static final String TABLE_VOITURE = "voiture";
    public static final String TABLE_CLIENT = "client";
    public static final String TABLE_RESERVATION = "reservation";
    public static final String TABLE_PAIEMENT = "paiement";

    // Colonnes Utilisateur
    public static final String COL_U_ID = "id";
    public static final String COL_U_USERNAME = "username";
    public static final String COL_U_PASSWORD = "password";
    public static final String COL_U_ROLE = "role";

    // Colonnes Voiture
    public static final String COL_V_ID = "id";
    public static final String COL_V_MARQUE = "marque";
    public static final String COL_V_MODELE = "modele";
    public static final String COL_V_ANNEE = "annee";
    public static final String COL_V_PRIX_JOUR = "prix_jour";
    public static final String COL_V_DISPONIBLE = "disponible";
    public static final String COL_V_IMAGE = "image";

    // Colonnes Client
    public static final String COL_C_ID = "id";
    public static final String COL_C_NOM = "nom";
    public static final String COL_C_PRENOM = "prenom";
    public static final String COL_C_EMAIL = "email";
    public static final String COL_C_TELEPHONE = "telephone";

    // Colonnes Reservation
    public static final String COL_R_ID = "id";
    public static final String COL_R_CLIENT_ID = "client_id";
    public static final String COL_R_VOITURE_ID = "voiture_id";
    public static final String COL_R_DATE_DEBUT = "date_debut";
    public static final String COL_R_DATE_FIN = "date_fin";
    public static final String COL_R_PRIX_TOTAL = "prix_total";
    public static final String COL_R_STATUT = "statut";

    // Colonnes Paiement
    public static final String COL_P_ID = "id";
    public static final String COL_P_RESERVATION_ID = "reservation_id";
    public static final String COL_P_MONTANT = "montant";
    public static final String COL_P_DATE_PAIEMENT = "date_paiement";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Création table Utilisateur
        db.execSQL("CREATE TABLE " + TABLE_UTILISATEUR + " (" +
                COL_U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_U_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_U_PASSWORD + " TEXT NOT NULL, " +
                COL_U_ROLE + " TEXT NOT NULL" +
                ")");

        // Création table Voiture
        db.execSQL("CREATE TABLE " + TABLE_VOITURE + " (" +
                COL_V_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_V_MARQUE + " TEXT NOT NULL, " +
                COL_V_MODELE + " TEXT NOT NULL, " +
                COL_V_ANNEE + " INTEGER NOT NULL, " +
                COL_V_PRIX_JOUR + " REAL NOT NULL, " +
                COL_V_DISPONIBLE + " INTEGER DEFAULT 1, " +
                COL_V_IMAGE + " TEXT" +
                ")");

        // Création table Client
        db.execSQL("CREATE TABLE " + TABLE_CLIENT + " (" +
                COL_C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_C_NOM + " TEXT NOT NULL, " +
                COL_C_PRENOM + " TEXT NOT NULL, " +
                COL_C_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_C_TELEPHONE + " TEXT NOT NULL" +
                ")");

        // Création table Reservation
        db.execSQL("CREATE TABLE " + TABLE_RESERVATION + " (" +
                COL_R_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_R_CLIENT_ID + " INTEGER NOT NULL, " +
                COL_R_VOITURE_ID + " INTEGER NOT NULL, " +
                COL_R_DATE_DEBUT + " TEXT NOT NULL, " +
                COL_R_DATE_FIN + " TEXT NOT NULL, " +
                COL_R_PRIX_TOTAL + " REAL NOT NULL, " +
                COL_R_STATUT + " TEXT NOT NULL DEFAULT 'en_attente', " +
                "FOREIGN KEY (" + COL_R_CLIENT_ID + ") REFERENCES " + TABLE_CLIENT + "(" + COL_C_ID + "), " +
                "FOREIGN KEY (" + COL_R_VOITURE_ID + ") REFERENCES " + TABLE_VOITURE + "(" + COL_V_ID + ")" +
                ")");

        // Création table Paiement
        db.execSQL("CREATE TABLE " + TABLE_PAIEMENT + " (" +
                COL_P_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_P_RESERVATION_ID + " INTEGER NOT NULL, " +
                COL_P_MONTANT + " REAL NOT NULL, " +
                COL_P_DATE_PAIEMENT + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COL_P_RESERVATION_ID + ") REFERENCES " + TABLE_RESERVATION + "(" + COL_R_ID + ")" +
                ")");

        // Insertion admin par défaut
        ContentValues admin = new ContentValues();
        admin.put(COL_U_USERNAME, "admin");
        admin.put(COL_U_PASSWORD, "admin123");
        admin.put(COL_U_ROLE, "admin");
        db.insert(TABLE_UTILISATEUR, null, admin);

        // Données de test voitures
        insertVoitureTest(db, "Toyota", "Corolla", 2021, 350.0);
        insertVoitureTest(db, "Dacia", "Logan", 2022, 250.0);
        insertVoitureTest(db, "Renault", "Clio", 2023, 300.0);
    }

    private void insertVoitureTest(SQLiteDatabase db, String marque, String modele, int annee, double prix) {
        ContentValues cv = new ContentValues();
        cv.put(COL_V_MARQUE, marque);
        cv.put(COL_V_MODELE, modele);
        cv.put(COL_V_ANNEE, annee);
        cv.put(COL_V_PRIX_JOUR, prix);
        cv.put(COL_V_DISPONIBLE, 1);
        db.insert(TABLE_VOITURE, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAIEMENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VOITURE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UTILISATEUR);
        onCreate(db);
    }

    // ==================== UTILISATEUR ====================

    public Utilisateur login(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_UTILISATEUR, null,
                COL_U_USERNAME + "=? AND " + COL_U_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Utilisateur u = new Utilisateur(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_U_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_ROLE))
            );
            cursor.close();
            return u;
        }
        return null;
    }

    public long addUtilisateur(Utilisateur u) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_U_USERNAME, u.getUsername());
        cv.put(COL_U_PASSWORD, u.getPassword());
        cv.put(COL_U_ROLE, u.getRole());
        return db.insert(TABLE_UTILISATEUR, null, cv);
    }

    // ==================== VOITURE ====================

    public long addVoiture(Voiture v) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_V_MARQUE, v.getMarque());
        cv.put(COL_V_MODELE, v.getModele());
        cv.put(COL_V_ANNEE, v.getAnnee());
        cv.put(COL_V_PRIX_JOUR, v.getPrixJour());
        cv.put(COL_V_DISPONIBLE, v.isDisponible() ? 1 : 0);
        cv.put(COL_V_IMAGE, v.getImage());
        return db.insert(TABLE_VOITURE, null, cv);
    }

    public int updateVoiture(Voiture v) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_V_MARQUE, v.getMarque());
        cv.put(COL_V_MODELE, v.getModele());
        cv.put(COL_V_ANNEE, v.getAnnee());
        cv.put(COL_V_PRIX_JOUR, v.getPrixJour());
        cv.put(COL_V_DISPONIBLE, v.isDisponible() ? 1 : 0);
        cv.put(COL_V_IMAGE, v.getImage());
        return db.update(TABLE_VOITURE, cv, COL_V_ID + "=?", new String[]{String.valueOf(v.getId())});
    }

    public int deleteVoiture(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_VOITURE, COL_V_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Voiture> getAllVoitures() {
        List<Voiture> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_VOITURE, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToVoiture(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Voiture> getVoituresDisponibles() {
        List<Voiture> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_VOITURE, null, COL_V_DISPONIBLE + "=1", null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToVoiture(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Voiture getVoitureById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_VOITURE, null, COL_V_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Voiture v = cursorToVoiture(cursor);
            cursor.close();
            return v;
        }
        return null;
    }

    private Voiture cursorToVoiture(Cursor cursor) {
        return new Voiture(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_V_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_V_MARQUE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_V_MODELE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_V_ANNEE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_V_PRIX_JOUR)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_V_DISPONIBLE)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(COL_V_IMAGE))
        );
    }

    // ==================== CLIENT ====================

    public long addClient(Client c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_C_NOM, c.getNom());
        cv.put(COL_C_PRENOM, c.getPrenom());
        cv.put(COL_C_EMAIL, c.getEmail());
        cv.put(COL_C_TELEPHONE, c.getTelephone());
        return db.insert(TABLE_CLIENT, null, cv);
    }

    public int updateClient(Client c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_C_NOM, c.getNom());
        cv.put(COL_C_PRENOM, c.getPrenom());
        cv.put(COL_C_EMAIL, c.getEmail());
        cv.put(COL_C_TELEPHONE, c.getTelephone());
        return db.update(TABLE_CLIENT, cv, COL_C_ID + "=?", new String[]{String.valueOf(c.getId())});
    }

    public int deleteClient(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CLIENT, COL_C_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Client> getAllClients() {
        List<Client> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CLIENT, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToClient(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Client getClientById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CLIENT, null, COL_C_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Client c = cursorToClient(cursor);
            cursor.close();
            return c;
        }
        return null;
    }

    private Client cursorToClient(Cursor cursor) {
        return new Client(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_C_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_C_NOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_C_PRENOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_C_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_C_TELEPHONE))
        );
    }

    // ==================== RESERVATION ====================

    public long addReservation(Reservation r) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_R_CLIENT_ID, r.getClientId());
        cv.put(COL_R_VOITURE_ID, r.getVoitureId());
        cv.put(COL_R_DATE_DEBUT, r.getDateDebut());
        cv.put(COL_R_DATE_FIN, r.getDateFin());
        cv.put(COL_R_PRIX_TOTAL, r.getPrixTotal());
        cv.put(COL_R_STATUT, r.getStatut());
        long id = db.insert(TABLE_RESERVATION, null, cv);
        if (id != -1) {
            // Marquer voiture comme non disponible
            ContentValues cvV = new ContentValues();
            cvV.put(COL_V_DISPONIBLE, 0);
            db.update(TABLE_VOITURE, cvV, COL_V_ID + "=?", new String[]{String.valueOf(r.getVoitureId())});
        }
        return id;
    }

    public int updateReservation(Reservation r) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_R_CLIENT_ID, r.getClientId());
        cv.put(COL_R_VOITURE_ID, r.getVoitureId());
        cv.put(COL_R_DATE_DEBUT, r.getDateDebut());
        cv.put(COL_R_DATE_FIN, r.getDateFin());
        cv.put(COL_R_PRIX_TOTAL, r.getPrixTotal());
        cv.put(COL_R_STATUT, r.getStatut());
        return db.update(TABLE_RESERVATION, cv, COL_R_ID + "=?", new String[]{String.valueOf(r.getId())});
    }

    public int cancelReservation(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Récupérer voiture_id avant annulation
        Cursor cursor = db.query(TABLE_RESERVATION, new String[]{COL_R_VOITURE_ID},
                COL_R_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int voitureId = cursor.getInt(0);
            cursor.close();
            // Rendre voiture disponible
            ContentValues cvV = new ContentValues();
            cvV.put(COL_V_DISPONIBLE, 1);
            db.update(TABLE_VOITURE, cvV, COL_V_ID + "=?", new String[]{String.valueOf(voitureId)});
        }
        ContentValues cv = new ContentValues();
        cv.put(COL_R_STATUT, "annulee");
        return db.update(TABLE_RESERVATION, cv, COL_R_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_RESERVATION + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToReservation(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    private Reservation cursorToReservation(Cursor cursor) {
        return new Reservation(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_R_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_R_CLIENT_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_R_VOITURE_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_R_DATE_DEBUT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_R_DATE_FIN)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_R_PRIX_TOTAL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_R_STATUT))
        );
    }

    // ==================== PAIEMENT ====================

    public long addPaiement(Paiement p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_P_RESERVATION_ID, p.getReservationId());
        cv.put(COL_P_MONTANT, p.getMontant());
        cv.put(COL_P_DATE_PAIEMENT, p.getDatePaiement());
        // Marquer réservation comme payée
        ContentValues cvR = new ContentValues();
        cvR.put(COL_R_STATUT, "payee");
        db.update(TABLE_RESERVATION, cvR, COL_R_ID + "=?", new String[]{String.valueOf(p.getReservationId())});
        return db.insert(TABLE_PAIEMENT, null, cv);
    }

    public List<Paiement> getAllPaiements() {
        List<Paiement> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PAIEMENT + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Paiement(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_P_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_P_RESERVATION_ID)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_P_MONTANT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_P_DATE_PAIEMENT))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ==================== STATS ====================
    public int countVoitures() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_VOITURE);
    }
    public int countClients() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_CLIENT);
    }
    public int countReservations() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_RESERVATION);
    }
    public int countVoituresDisponibles() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_VOITURE + " WHERE " + COL_V_DISPONIBLE + "=1");
    }

    private int getCount(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // ==================== GESTION UTILISATEURS ====================

    public List<Utilisateur> getAllUtilisateurs() {
        List<Utilisateur> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_UTILISATEUR + " ORDER BY role, username", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Utilisateur(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_U_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_U_ROLE))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int deleteUtilisateur(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_UTILISATEUR, COL_U_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ==================== RAPPORT / RECETTES ====================

    public double getTotalRecettes() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(montant) FROM " + TABLE_PAIEMENT, null);
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public int countPaiements() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_PAIEMENT);
    }

    public int countReservationsActives() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_RESERVATION
                + " WHERE statut != 'annulee'");
    }
}
