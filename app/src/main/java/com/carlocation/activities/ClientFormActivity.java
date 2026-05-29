package com.carlocation.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Client;

public class ClientFormActivity extends AppCompatActivity {

    private EditText etNom, etPrenom, etEmail, etTelephone;
    private Button btnSave;
    private DatabaseHelper db;
    private int clientId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_form);

        db = DatabaseHelper.getInstance(this);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmail = findViewById(R.id.etEmail);
        etTelephone = findViewById(R.id.etTelephone);
        btnSave = findViewById(R.id.btnSave);

        clientId = getIntent().getIntExtra("client_id", -1);

        if (clientId != -1) {
            setTitle("Modifier client");
            Client c = db.getClientById(clientId);
            if (c != null) {
                etNom.setText(c.getNom());
                etPrenom.setText(c.getPrenom());
                etEmail.setText(c.getEmail());
                etTelephone.setText(c.getTelephone());
            }
        } else {
            setTitle("Ajouter client");
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || telephone.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        Client c = new Client(clientId, nom, prenom, email, telephone);

        if (clientId == -1) {
            long id = db.addClient(c);
            if (id != -1) {
                Toast.makeText(this, "Client ajouté", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Email déjà utilisé", Toast.LENGTH_SHORT).show();
            }
        } else {
            db.updateClient(c);
            Toast.makeText(this, "Client modifié", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
