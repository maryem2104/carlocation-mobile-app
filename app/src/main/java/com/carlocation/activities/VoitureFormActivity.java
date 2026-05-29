package com.carlocation.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Voiture;

public class VoitureFormActivity extends AppCompatActivity {

    private EditText etMarque, etModele, etAnnee, etPrixJour;
    private CheckBox cbDisponible;
    private Button btnSave;
    private DatabaseHelper db;
    private int voitureId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voiture_form);

        db = DatabaseHelper.getInstance(this);

        etMarque = findViewById(R.id.etMarque);
        etModele = findViewById(R.id.etModele);
        etAnnee = findViewById(R.id.etAnnee);
        etPrixJour = findViewById(R.id.etPrixJour);
        cbDisponible = findViewById(R.id.cbDisponible);
        btnSave = findViewById(R.id.btnSave);

        voitureId = getIntent().getIntExtra("voiture_id", -1);

        if (voitureId != -1) {
            // Mode modification
            setTitle("Modifier voiture");
            Voiture v = db.getVoitureById(voitureId);
            if (v != null) {
                etMarque.setText(v.getMarque());
                etModele.setText(v.getModele());
                etAnnee.setText(String.valueOf(v.getAnnee()));
                etPrixJour.setText(String.valueOf(v.getPrixJour()));
                cbDisponible.setChecked(v.isDisponible());
            }
        } else {
            setTitle("Ajouter voiture");
            cbDisponible.setChecked(true);
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String marque = etMarque.getText().toString().trim();
        String modele = etModele.getText().toString().trim();
        String anneeStr = etAnnee.getText().toString().trim();
        String prixStr = etPrixJour.getText().toString().trim();

        if (marque.isEmpty() || modele.isEmpty() || anneeStr.isEmpty() || prixStr.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        int annee;
        double prix;
        try {
            annee = Integer.parseInt(anneeStr);
            prix = Double.parseDouble(prixStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Année et prix doivent être des nombres", Toast.LENGTH_SHORT).show();
            return;
        }

        Voiture v = new Voiture(voitureId, marque, modele, annee, prix, cbDisponible.isChecked(), null);

        if (voitureId == -1) {
            long id = db.addVoiture(v);
            if (id != -1) {
                Toast.makeText(this, "Voiture ajoutée", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        } else {
            int rows = db.updateVoiture(v);
            if (rows > 0) {
                Toast.makeText(this, "Voiture modifiée", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
