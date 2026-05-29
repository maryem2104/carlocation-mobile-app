package com.carlocation.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Paiement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaiementFormActivity extends AppCompatActivity {

    private EditText etMontant;
    private TextView tvInfo;
    private Button btnPayer;
    private DatabaseHelper db;
    private int reservationId;
    private double montantTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paiement_form);
        setTitle("Enregistrer un paiement");

        db = DatabaseHelper.getInstance(this);
        etMontant = findViewById(R.id.etMontant);
        tvInfo = findViewById(R.id.tvInfo);
        btnPayer = findViewById(R.id.btnPayer);

        reservationId = getIntent().getIntExtra("reservation_id", -1);
        montantTotal = getIntent().getDoubleExtra("montant", 0);

        tvInfo.setText("Réservation #" + reservationId + "\nMontant total: " + montantTotal + " MAD");
        etMontant.setText(String.valueOf(montantTotal));

        btnPayer.setOnClickListener(v -> save());
    }

    private void save() {
        String montantStr = etMontant.getText().toString().trim();
        if (montantStr.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un montant", Toast.LENGTH_SHORT).show();
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(montantStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Montant invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Paiement p = new Paiement(0, reservationId, montant, date);
        long id = db.addPaiement(p);

        if (id != -1) {
            Toast.makeText(this, "Paiement enregistré avec succès", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors du paiement", Toast.LENGTH_SHORT).show();
        }
    }
}
