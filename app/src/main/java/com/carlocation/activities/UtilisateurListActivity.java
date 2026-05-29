package com.carlocation.activities;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Utilisateur;
import com.carlocation.utils.SessionManager;
import java.util.List;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

public class UtilisateurListActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_utilisateur_list);
        setTitle("Gestion des utilisateurs");

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        if (!session.isAdmin()) {
            Toast.makeText(this, "Accès refusé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        listView = findViewById(R.id.listUtilisateurs);
        loadData();

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Utilisateur u = (Utilisateur) listView.getAdapter().getItem(position);
            if ("admin".equals(u.getUsername())) {
                Toast.makeText(this, "Impossible de supprimer l'admin principal", Toast.LENGTH_SHORT).show();
                return true;
            }
            new AlertDialog.Builder(this)
                .setTitle("Supprimer utilisateur")
                .setMessage("Supprimer " + u.getUsername() + " (" + u.getRole() + ") ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    db.deleteUtilisateur(u.getId());
                    Toast.makeText(this, "Utilisateur supprimé", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Annuler", null).show();
            return true;
        });
    }

    private void loadData() {
        List<Utilisateur> users = db.getAllUtilisateurs();
        ArrayAdapter<Utilisateur> adapter = new ArrayAdapter<Utilisateur>(this, 0, users) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (convertView == null)
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_utilisateur, parent, false);
                Utilisateur u = getItem(position);
                ((TextView) convertView.findViewById(R.id.tvUsername)).setText(u.getUsername());
                TextView tvRole = convertView.findViewById(R.id.tvRole);
                tvRole.setText(u.getRole().toUpperCase());
                int color;
                switch (u.getRole()) {
                    case "admin":   color = 0xFF1565C0; break;
                    case "employe": color = 0xFF4CAF50; break;
                    default:        color = 0xFF9E9E9E; break;
                }
                tvRole.setTextColor(color);
                return convertView;
            }
        };
        listView.setAdapter(adapter);
    }
}
