package com.carlocation.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.carlocation.R;
import com.carlocation.database.DatabaseHelper;
import com.carlocation.models.Client;
import com.carlocation.models.Reservation;
import com.carlocation.models.Voiture;
import java.util.List;

public class ReservationAdapter extends ArrayAdapter<Reservation> {

    private final DatabaseHelper db;

    public ReservationAdapter(Context context, List<Reservation> reservations, DatabaseHelper db) {
        super(context, 0, reservations);
        this.db = db;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_reservation, parent, false);

        Reservation r = getItem(position);
        Client client = db.getClientById(r.getClientId());
        Voiture voiture = db.getVoitureById(r.getVoitureId());

        String clientName = client != null ? client.getPrenom() + " " + client.getNom() : "Client #" + r.getClientId();
        String voitureName = voiture != null ? voiture.getMarque() + " " + voiture.getModele() : "Voiture #" + r.getVoitureId();

        ((TextView) convertView.findViewById(R.id.tvResId)).setText("#" + r.getId());
        ((TextView) convertView.findViewById(R.id.tvResClient)).setText(clientName);
        ((TextView) convertView.findViewById(R.id.tvResVoiture)).setText(voitureName);
        ((TextView) convertView.findViewById(R.id.tvResDates))
                .setText(r.getDateDebut() + " → " + r.getDateFin());
        ((TextView) convertView.findViewById(R.id.tvResPrix)).setText(r.getPrixTotal() + " MAD");

        TextView tvStatut = convertView.findViewById(R.id.tvResStatut);
        tvStatut.setText(r.getStatut().toUpperCase());
        switch (r.getStatut()) {
            case "payee": tvStatut.setTextColor(Color.parseColor("#4CAF50")); break;
            case "annulee": tvStatut.setTextColor(Color.parseColor("#F44336")); break;
            case "confirmee": tvStatut.setTextColor(Color.parseColor("#2196F3")); break;
            default: tvStatut.setTextColor(Color.parseColor("#FF9800")); break;
        }

        return convertView;
    }
}
