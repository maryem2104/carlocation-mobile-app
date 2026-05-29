package com.carlocation.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;

public class RapportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rapport);
        setTitle("Rapport & Statistiques");

        DatabaseHelper db = DatabaseHelper.getInstance(this);

        TextView tvStats = findViewById(R.id.tvStats);

        int nbVoitures    = db.countVoitures();
        int nbDispos      = db.countVoituresDisponibles();
        int nbClients     = db.countClients();
        int nbRes         = db.countReservations();
        int nbResActives  = db.countReservationsActives();
        int nbPaiements   = db.countPaiements();
        double recettes   = db.getTotalRecettes();
        double tauxOccup  = nbVoitures > 0
            ? ((nbVoitures - nbDispos) * 100.0 / nbVoitures) : 0;

        String rapport =
            "═══════════════════════════\n" +
            "        RAPPORT GÉNÉRAL\n" +
            "═══════════════════════════\n\n" +
            "🚗  PARC AUTOMOBILE\n" +
            "    Total voitures      : " + nbVoitures + "\n" +
            "    Disponibles         : " + nbDispos + "\n" +
            "    Louées              : " + (nbVoitures - nbDispos) + "\n" +
            "    Taux d'occupation   : " + String.format("%.1f", tauxOccup) + " %\n\n" +
            "👤  CLIENTS\n" +
            "    Total clients       : " + nbClients + "\n\n" +
            "📋  RÉSERVATIONS\n" +
            "    Total              : " + nbRes + "\n" +
            "    Actives            : " + nbResActives + "\n" +
            "    Annulées           : " + (nbRes - nbResActives) + "\n\n" +
            "💰  PAIEMENTS\n" +
            "    Nb paiements       : " + nbPaiements + "\n" +
            "    Total recettes     : " + String.format("%.2f", recettes) + " MAD\n" +
            "    Moyenne/paiement   : " + (nbPaiements > 0 ? String.format("%.2f", recettes / nbPaiements) : "0") + " MAD\n\n" +
            "═══════════════════════════";

        tvStats.setText(rapport);
    }
}
