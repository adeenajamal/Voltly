package com.example.voltly;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class BillAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<String> months;
    private final ArrayList<Double> costs;

    public BillAdapter(Context context,
                       ArrayList<String> months,
                       ArrayList<Double> costs) {
        this.context = context;
        this.months = months;
        this.costs = costs;
    }

    @Override
    public int getCount() {
        return months.size();
    }

    @Override
    public Object getItem(int position) {
        return months.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_bill, parent, false);
        }

        TextView textMonth =
                convertView.findViewById(R.id.textBillMonth);

        TextView textCost =
                convertView.findViewById(R.id.textBillCost);

        textMonth.setText(months.get(position));

        textCost.setText(String.format(
                Locale.US,
                "RM %.2f",
                costs.get(position)
        ));

        return convertView;
    }
}
