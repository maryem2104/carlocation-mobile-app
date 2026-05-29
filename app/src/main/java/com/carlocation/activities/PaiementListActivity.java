package com.carlocation.activities;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.carlocation.R;
import com.carlocation.adapters.PaiementAdapter;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Paiement;
import java.util.List;

public class PaiementListActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvTotal;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paiement_list);
        setTitle("Historique des paiements");

        db = DatabaseHelper.getInstance(this);
        listView = findViewById(R.id.listPaiements);
        tvTotal  = findViewById(R.id.tvTotal);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Paiement> paiements = db.getAllPaiements();
        listView.setAdapter(new PaiementAdapter(this, paiements));
        double total = db.getTotalRecettes();
        tvTotal.setText("Total encaissé : " + String.format("%.2f", total) + " MAD");
    }
}
