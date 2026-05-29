package com.carlocation.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.adapters.VoitureAdapter;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Voiture;
import com.carlocation.utils.SearchFilterHelper;
import com.carlocation.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class VoitureListActivity extends AppCompatActivity {

    private ListView listView;
    private VoitureAdapter adapter;
    private DatabaseHelper db;
    private List<Voiture> allVoitures;
    private SessionManager session;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voiture_list);
        setTitle("Voitures");

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        listView = findViewById(R.id.listVoitures);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);
        Button btnTous = findViewById(R.id.btnTous);
        Button btnDispo = findViewById(R.id.btnDisponibles);
        Button btnIndispo = findViewById(R.id.btnIndisponibles);

        fab.setVisibility(session.canEdit() ? android.view.View.VISIBLE : android.view.View.GONE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, VoitureFormActivity.class)));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Voiture v = (Voiture) adapter.getItem(position);
            if (session.canEdit()) {
                Intent intent = new Intent(this, VoitureFormActivity.class);
                intent.putExtra("voiture_id", v.getId());
                startActivity(intent);
            } else {
                new AlertDialog.Builder(this)
                    .setTitle(v.getMarque() + " " + v.getModele())
                    .setMessage("Année: " + v.getAnnee() + "\nPrix/jour: " + v.getPrixJour() + " MAD\nDisponible: " + (v.isDisponible() ? "Oui" : "Non"))
                    .setPositiveButton("OK", null).show();
            }
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (!session.canEdit()) return true;
            Voiture v = (Voiture) adapter.getItem(position);
            new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Supprimer " + v.getMarque() + " " + v.getModele() + " ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    db.deleteVoiture(v.getId());
                    Toast.makeText(this, "Voiture supprimée", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Annuler", null).show();
            return true;
        });

        btnTous.setOnClickListener(v -> refreshAdapter(allVoitures));
        btnDispo.setOnClickListener(v -> {
            List<Voiture> dispo = new ArrayList<>();
            for (Voiture vo : allVoitures) if (vo.isDisponible()) dispo.add(vo);
            refreshAdapter(dispo);
        });
        btnIndispo.setOnClickListener(v -> {
            List<Voiture> indispo = new ArrayList<>();
            for (Voiture vo : allVoitures) if (!vo.isDisponible()) indispo.add(vo);
            refreshAdapter(indispo);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        allVoitures = db.getAllVoitures();
        refreshAdapter(allVoitures);
        SearchFilterHelper.attachSearch(etSearch, allVoitures,
                new SearchFilterHelper.FilterCallback<Voiture>() {
                    @Override
                    public boolean matches(Voiture item, String query) {
                        return item.getMarque().toLowerCase().contains(query)
                                || item.getModele().toLowerCase().contains(query);
                    }
                    @Override
                    public void onResult(List<Voiture> filtered) {
                        refreshAdapter(filtered);
                    }
                });
    }

    private void refreshAdapter(List<Voiture> list) {
        adapter = new VoitureAdapter(this, list);
        listView.setAdapter(adapter);
    }
}
