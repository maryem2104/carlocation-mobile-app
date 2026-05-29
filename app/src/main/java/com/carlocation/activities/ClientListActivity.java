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
import com.carlocation.adapters.ClientAdapter;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Client;
import com.carlocation.utils.SearchFilterHelper;
import com.carlocation.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class ClientListActivity extends AppCompatActivity {

    private ListView listView;
    private ClientAdapter adapter;
    private DatabaseHelper db;
    private List<Client> allClients;
    private SessionManager session;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_list);
        setTitle("Clients");

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        listView = findViewById(R.id.listClients);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);

        fab.setVisibility(session.canEdit() ? android.view.View.VISIBLE : android.view.View.GONE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, ClientFormActivity.class)));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (!session.canEdit()) return;
            Client c = (Client) adapter.getItem(position);
            Intent intent = new Intent(this, ClientFormActivity.class);
            intent.putExtra("client_id", c.getId());
            startActivity(intent);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (!session.canEdit()) return true;
            Client c = (Client) adapter.getItem(position);
            new AlertDialog.Builder(this)
                .setTitle("Supprimer client")
                .setMessage("Supprimer " + c.getPrenom() + " " + c.getNom() + " ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    db.deleteClient(c.getId());
                    Toast.makeText(this, "Client supprimé", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Annuler", null).show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        allClients = db.getAllClients();
        refreshAdapter(allClients);
        SearchFilterHelper.attachSearch(etSearch, allClients,
                new SearchFilterHelper.FilterCallback<Client>() {
                    @Override
                    public boolean matches(Client item, String query) {
                        return item.getNom().toLowerCase().contains(query)
                                || item.getPrenom().toLowerCase().contains(query)
                                || item.getEmail().toLowerCase().contains(query)
                                || item.getTelephone().contains(query);
                    }
                    @Override
                    public void onResult(List<Client> filtered) {
                        refreshAdapter(filtered);
                    }
                });
    }
    private void refreshAdapter(List<Client> list) {
        adapter = new ClientAdapter(this, list);
        listView.setAdapter(adapter);
    }
}
