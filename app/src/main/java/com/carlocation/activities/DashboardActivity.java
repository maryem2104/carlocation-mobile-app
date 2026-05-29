package com.carlocation.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.utils.SessionManager;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;
    private TextView tvWelcome, tvNbVoitures, tvNbClients, tvNbReservations, tvNbDispo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvWelcome       = findViewById(R.id.tvWelcome);
        tvNbVoitures    = findViewById(R.id.tvNbVoitures);
        tvNbClients     = findViewById(R.id.tvNbClients);
        tvNbReservations= findViewById(R.id.tvNbReservations);
        tvNbDispo       = findViewById(R.id.tvNbDispo);

        tvWelcome.setText("Bonjour, " + session.getUsername() + "  •  " + session.getRole().toUpperCase());

        Button btnVoitures    = findViewById(R.id.btnVoitures);
        Button btnClients     = findViewById(R.id.btnClients);
        Button btnReservations= findViewById(R.id.btnReservations);
        Button btnPaiements   = findViewById(R.id.btnPaiements);
        Button btnUtilisateurs= findViewById(R.id.btnUtilisateurs);
        Button btnLogout      = findViewById(R.id.btnLogout);

        // Section admin uniquement
        btnClients.setVisibility(session.canEdit() ? View.VISIBLE : View.GONE);
        btnPaiements.setVisibility(session.canEdit() ? View.VISIBLE : View.GONE);
        btnUtilisateurs.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);

        btnVoitures.setOnClickListener(v -> startActivity(new Intent(this, VoitureListActivity.class)));
        btnClients.setOnClickListener(v -> startActivity(new Intent(this, ClientListActivity.class)));
        btnReservations.setOnClickListener(v -> startActivity(new Intent(this, ReservationListActivity.class)));
        btnPaiements.setOnClickListener(v -> startActivity(new Intent(this, PaiementListActivity.class)));
        btnUtilisateurs.setOnClickListener(v -> startActivity(new Intent(this, UtilisateurListActivity.class)));
        Button btnRapport = findViewById(R.id.btnRapport);
        btnRapport.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);
        btnRapport.setOnClickListener(v -> startActivity(new Intent(this, RapportActivity.class)));

        btnLogout.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vous déconnecter ?")
                .setPositiveButton("Oui", (d, w) -> {
                    session.clear();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Non", null).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvNbVoitures.setText(String.valueOf(db.countVoitures()));
        tvNbClients.setText(String.valueOf(db.countClients()));
        tvNbReservations.setText(String.valueOf(db.countReservations()));
        tvNbDispo.setText(String.valueOf(db.countVoituresDisponibles()));
    }
}
