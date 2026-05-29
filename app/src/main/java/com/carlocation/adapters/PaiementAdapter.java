package com.carlocation.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.carlocation.R;
import com.carlocation.models.Paiement;
import java.util.List;

public class PaiementAdapter extends ArrayAdapter<Paiement> {

    public PaiementAdapter(Context context, List<Paiement> paiements) {
        super(context, 0, paiements);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_paiement, parent, false);

        Paiement p = getItem(position);
        ((TextView) convertView.findViewById(R.id.tvPaiementId))
                .setText("Paiement #" + p.getId());
        ((TextView) convertView.findViewById(R.id.tvPaiementReservation))
                .setText("Réservation #" + p.getReservationId());
        ((TextView) convertView.findViewById(R.id.tvPaiementMontant))
                .setText(p.getMontant() + " MAD");
        ((TextView) convertView.findViewById(R.id.tvPaiementDate))
                .setText(p.getDatePaiement());
        return convertView;
    }
}
