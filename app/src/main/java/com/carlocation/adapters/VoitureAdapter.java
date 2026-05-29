package com.carlocation.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.carlocation.R;
import com.carlocation.models.Voiture;
import java.util.List;

public class VoitureAdapter extends ArrayAdapter<Voiture> {

    public VoitureAdapter(Context context, List<Voiture> voitures) {
        super(context, 0, voitures);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_voiture, parent, false);

        Voiture v = getItem(position);
        ((TextView) convertView.findViewById(R.id.tvNomVoiture))
                .setText(v.getMarque() + " " + v.getModele() + " (" + v.getAnnee() + ")");
        ((TextView) convertView.findViewById(R.id.tvPrix))
                .setText(v.getPrixJour() + " MAD/jour");
        TextView tvDispo = convertView.findViewById(R.id.tvDisponible);
        tvDispo.setText(v.isDisponible() ? "✓ Disponible" : "✗ Indisponible");
        tvDispo.setTextColor(v.isDisponible() ?
                getContext().getColor(R.color.colorSuccess) :
                getContext().getColor(R.color.colorDanger));
        return convertView;
    }
}
