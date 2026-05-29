package com.carlocation.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.carlocation.R;
import com.carlocation.models.Client;
import java.util.List;

public class ClientAdapter extends ArrayAdapter<Client> {

    public ClientAdapter(Context context, List<Client> clients) {
        super(context, 0, clients);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client, parent, false);

        Client c = getItem(position);
        ((TextView) convertView.findViewById(R.id.tvNomClient))
                .setText(c.getPrenom() + " " + c.getNom());
        ((TextView) convertView.findViewById(R.id.tvEmailClient))
                .setText(c.getEmail());
        ((TextView) convertView.findViewById(R.id.tvTelClient))
                .setText("📞 " + c.getTelephone());
        // Initial letter avatar
        String initial = c.getPrenom().isEmpty() ? "?" : String.valueOf(c.getPrenom().charAt(0)).toUpperCase();
        ((TextView) convertView.findViewById(R.id.tvAvatar)).setText(initial);
        return convertView;
    }
}
