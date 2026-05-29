package com.carlocation.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Client;
import com.carlocation.models.Reservation;
import com.carlocation.models.Voiture;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReservationFormActivity extends AppCompatActivity {

    private Spinner spinnerClient, spinnerVoiture;
    private TextView etDateDebut, etDateFin, tvPrixTotal;
    private Button btnSave;
    private DatabaseHelper db;
    private List<Client> clients;
    private List<Voiture> voitures;
    private int reservationId = -1;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_form);

        db = DatabaseHelper.getInstance(this);

        spinnerClient = findViewById(R.id.spinnerClient);
        spinnerVoiture = findViewById(R.id.spinnerVoiture);
        etDateDebut = findViewById(R.id.etDateDebut);
        etDateFin = findViewById(R.id.etDateFin);
        tvPrixTotal = findViewById(R.id.tvPrixTotal);
        btnSave = findViewById(R.id.btnSave);

        // Charger clients
        clients = db.getAllClients();
        List<String> clientNames = new ArrayList<>();
        for (Client c : clients) clientNames.add(c.getPrenom() + " " + c.getNom());
        spinnerClient.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, clientNames));

        // Charger voitures disponibles
        voitures = db.getVoituresDisponibles();
        List<String> voitureNames = new ArrayList<>();
        for (Voiture v : voitures) voitureNames.add(v.getMarque() + " " + v.getModele() + " - " + v.getPrixJour() + " MAD/j");
        spinnerVoiture.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, voitureNames));

        // Date pickers
        etDateDebut.setOnClickListener(v -> showDatePicker(true));
        etDateFin.setOnClickListener(v -> showDatePicker(false));

        spinnerVoiture.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, android.view.View v, int pos, long id) { calculerPrix(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        reservationId = getIntent().getIntExtra("reservation_id", -1);
        setTitle(reservationId == -1 ? "Nouvelle réservation" : "Modifier réservation");

        btnSave.setOnClickListener(v -> save());
    }

    private void showDatePicker(boolean isDebut) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day);
            String date = sdf.format(selected.getTime());
            if (isDebut) etDateDebut.setText(date);
            else etDateFin.setText(date);
            calculerPrix();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void calculerPrix() {
        String debut = etDateDebut.getText().toString();
        String fin = etDateFin.getText().toString();
        if (!debut.isEmpty() && !fin.isEmpty() && spinnerVoiture.getSelectedItemPosition() >= 0
                && spinnerVoiture.getSelectedItemPosition() < voitures.size()) {
            try {
                Date dDebut = sdf.parse(debut);
                Date dFin = sdf.parse(fin);
                if (dFin != null && dDebut != null && dFin.after(dDebut)) {
                    long diff = dFin.getTime() - dDebut.getTime();
                    int jours = (int) (diff / (1000 * 60 * 60 * 24));
                    double prixJour = voitures.get(spinnerVoiture.getSelectedItemPosition()).getPrixJour();
                    double total = jours * prixJour;
                    tvPrixTotal.setText("Prix total: " + total + " MAD (" + jours + " jours)");
                }
            } catch (Exception ignored) {}
        }
    }

    private void save() {
        if (clients.isEmpty() || voitures.isEmpty()) {
            Toast.makeText(this, "Aucun client ou voiture disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateDebut = etDateDebut.getText().toString();
        String dateFin = etDateFin.getText().toString();

        if (dateDebut.isEmpty() || dateFin.isEmpty()) {
            Toast.makeText(this, "Veuillez sélectionner les dates", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date dDebut = sdf.parse(dateDebut);
            Date dFin = sdf.parse(dateFin);
            if (dFin == null || !dFin.after(dDebut)) {
                Toast.makeText(this, "La date de fin doit être après la date de début", Toast.LENGTH_SHORT).show();
                return;
            }

            long diff = dFin.getTime() - dDebut.getTime();
            int jours = (int) (diff / (1000 * 60 * 60 * 24));
            Client client = clients.get(spinnerClient.getSelectedItemPosition());
            Voiture voiture = voitures.get(spinnerVoiture.getSelectedItemPosition());
            double total = jours * voiture.getPrixJour();

            Reservation r = new Reservation(reservationId, client.getId(), voiture.getId(),
                    dateDebut, dateFin, total, "confirmee");

            if (reservationId == -1) {
                long id = db.addReservation(r);
                if (id != -1) {
                    Toast.makeText(this, "Réservation créée", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erreur lors de la création", Toast.LENGTH_SHORT).show();
                }
            } else {
                db.updateReservation(r);
                Toast.makeText(this, "Réservation modifiée", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
