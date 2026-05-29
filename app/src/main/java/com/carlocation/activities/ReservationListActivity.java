package com.carlocation.activities;
import java.util.ArrayList;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.adapters.ReservationAdapter;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Client;
import com.carlocation.models.Reservation;
import com.carlocation.models.Voiture;
import com.carlocation.utils.SearchFilterHelper;
import com.carlocation.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class ReservationListActivity extends AppCompatActivity {

    private ListView listView;
    private ReservationAdapter adapter;
    private DatabaseHelper db;
    private List<Reservation> allReservations;
    private SessionManager session;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_list);
        setTitle("Réservations");

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        listView = findViewById(R.id.listReservations);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);

        fab.setVisibility(session.canEdit() ? android.view.View.VISIBLE : android.view.View.GONE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, ReservationFormActivity.class)));

        // Filtres statut
        findViewById(R.id.btnTous).setOnClickListener(v -> refreshAdapter(allReservations));
        findViewById(R.id.btnConfirmees).setOnClickListener(v -> filterByStatut("confirmee"));
        findViewById(R.id.btnPayees).setOnClickListener(v -> filterByStatut("payee"));
        findViewById(R.id.btnAnnulees).setOnClickListener(v -> filterByStatut("annulee"));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Reservation r = (Reservation) adapter.getItem(position);
            if (!session.canEdit()) return;

            String[] options;
            if ("annulee".equals(r.getStatut())) {
                options = new String[]{"Voir détails"};
            } else if ("payee".equals(r.getStatut())) {
                options = new String[]{"Voir détails", "Annuler réservation"};
            } else {
                options = new String[]{"Modifier", "Annuler réservation", "Enregistrer paiement"};
            }

            new AlertDialog.Builder(this)
                .setTitle("Réservation #" + r.getId())
                .setItems(options, (dialog, which) -> {
                    if ("Modifier".equals(options[which])) {
                        Intent intent = new Intent(this, ReservationFormActivity.class);
                        intent.putExtra("reservation_id", r.getId());
                        startActivity(intent);
                    } else if ("Annuler réservation".equals(options[which])) {
                        confirmCancel(r);
                    } else if ("Enregistrer paiement".equals(options[which])) {
                        Intent intent = new Intent(this, PaiementFormActivity.class);
                        intent.putExtra("reservation_id", r.getId());
                        intent.putExtra("montant", r.getPrixTotal());
                        startActivity(intent);
                    } else {
                        showDetails(r);
                    }
                }).show();
        });
    }

    private void confirmCancel(Reservation r) {
        new AlertDialog.Builder(this)
            .setTitle("Confirmer l'annulation")
            .setMessage("Annuler la réservation #" + r.getId() + " ?\nLa voiture sera de nouveau disponible.")
            .setPositiveButton("Annuler la réservation", (d, w) -> {
                db.cancelReservation(r.getId());
                Toast.makeText(this, "Réservation annulée", Toast.LENGTH_SHORT).show();
                loadData();
            })
            .setNegativeButton("Retour", null).show();
    }

    private void showDetails(Reservation r) {
        Client client = db.getClientById(r.getClientId());
        Voiture voiture = db.getVoitureById(r.getVoitureId());
        String clientStr = client != null ? client.getPrenom() + " " + client.getNom() : "N/A";
        String voitureStr = voiture != null ? voiture.getMarque() + " " + voiture.getModele() : "N/A";
        new AlertDialog.Builder(this)
            .setTitle("Détails réservation #" + r.getId())
            .setMessage("Client: " + clientStr
                + "\nVoiture: " + voitureStr
                + "\nDu: " + r.getDateDebut()
                + "\nAu: " + r.getDateFin()
                + "\nPrix total: " + r.getPrixTotal() + " MAD"
                + "\nStatut: " + r.getStatut().toUpperCase())
            .setPositiveButton("OK", null).show();
    }

    private void filterByStatut(String statut) {
        java.util.List<Reservation> filtered = new java.util.ArrayList<>();
        for (Reservation r : allReservations) if (statut.equals(r.getStatut())) filtered.add(r);
        refreshAdapter(filtered);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        allReservations = db.getAllReservations();
        refreshAdapter(allReservations);
        SearchFilterHelper.attachSearch(etSearch, allReservations,
                new SearchFilterHelper.FilterCallback<Reservation>() {
                    @Override
                    public boolean matches(Reservation item, String query) {
                        return String.valueOf(item.getId()).contains(query)
                                || item.getStatut().toLowerCase().contains(query)
                                || item.getDateDebut().contains(query)
                                || item.getDateFin().contains(query);
                    }
                    @Override
                    public void onResult(List<Reservation> filtered) {
                        refreshAdapter(filtered);
                    }
                });
    }

    private void refreshAdapter(List<Reservation> list) {
        adapter = new ReservationAdapter(this, list, db);
        listView.setAdapter(adapter);
    }
}
